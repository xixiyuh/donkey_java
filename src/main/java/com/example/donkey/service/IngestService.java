package com.example.donkey.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.domain.entity.MatingEventRaw;
import com.example.donkey.domain.entity.Rule;
import com.example.donkey.dto.IngestEventRequest;
import com.example.donkey.mapper.MatingEventEffectiveMapper;
import com.example.donkey.mapper.MatingEventRawMapper;
import com.example.donkey.mapper.RuleMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * IngestService（同步版）
 *
 * 核心流程：
 *  1）幂等：原始事件按 deviceId + frameIndex 唯一，重复上报直接丢弃
 *  2）基础过滤：上半区 + 面积 + 宽高比
 *  3）窗口统计：
 *      - 10s 内事件数 >= minCount10s
 *      - 10s 内中心点位置方差 <= maxPositionVar
 *  4）时空去重：最近一次有效事件，按时间差 + 像素距离做去重
 *  5）写入 effective 表，并更新 Redis 中“最近有效事件”
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IngestService {

    // ====== Mapper（MyBatis-Plus）======
    private final RuleMapper ruleMapper;
    private final MatingEventRawMapper rawMapper;
    private final MatingEventEffectiveMapper effectiveMapper;

    // ====== Redis & 指标 ======
    private final StringRedisTemplate stringRedisTemplate;
    private final MeterRegistry meterRegistry;

    /**
     * 是否允许“自动创建默认规则”
     * true：如果设备没有规则，则用一套默认值立刻创建
     * false：没有规则时直接抛异常，提示“请先配置”
     */
    @Value("${donkey.auto-create-default-rule:true}")
    private boolean autoCreateDefaultRule;

    // Prometheus 指标
    private Counter ingestReceived;
    private Counter ingestRawSaved;
    private Counter ingestDuplicate;
    private Counter filterBasicPass;
    private Counter filterBasicFail;
    private Counter window10sPass;
    private Counter window10sFail;
    private Counter window10sVarPass;
    private Counter window10sVarFail;
    private Counter dedupSkipped;
    private Counter effectiveSaved;

    @PostConstruct
    public void initMeters() {
        ingestReceived      = meterRegistry.counter("ingest.received");
        ingestRawSaved      = meterRegistry.counter("ingest.raw_saved");
        ingestDuplicate     = meterRegistry.counter("ingest.duplicate");
        filterBasicPass     = meterRegistry.counter("filter.basic.pass");
        filterBasicFail     = meterRegistry.counter("filter.basic.fail");
        window10sPass       = meterRegistry.counter("window.10s.pass");
        window10sFail       = meterRegistry.counter("window.10s.fail");
        window10sVarPass    = meterRegistry.counter("window.10s.var.pass");
        window10sVarFail    = meterRegistry.counter("window.10s.var.fail");
        dedupSkipped        = meterRegistry.counter("dedup.skipped");
        effectiveSaved      = meterRegistry.counter("effective.saved");
    }

    /**
     * 对外暴露的同步方法：Controller 直接调用
     */
    @Transactional
    public String ingest(IngestEventRequest req) {
        ingestReceived.increment(); // 总接入计数
        return doIngestSync(req);
    }

    // ===================== 核心同步逻辑 =====================

    /**
     * 真正的业务逻辑：
     *  1）加载规则（带默认规则开关）
     *  2）原始事件入库（幂等）
     *  3）基础过滤
     *  4）窗口统计（10s 计数 & 10s 位置方差）
     *  5）时空去重（Redis Hash）
     *  6）写 effective 表 & 更新 Redis
     */

    protected String doIngestSync(IngestEventRequest req) {
        final String deviceId = req.getDeviceId();

        // 1. 加载规则（设备级），支持“自动创建默认规则”的开关
        Rule rule = ruleMapper.selectOne(
                new LambdaQueryWrapper<Rule>()
                        .eq(Rule::getDeviceId, deviceId)
        );

        if (rule == null) {
            if (!autoCreateDefaultRule) {
                // 开关关闭：严格要求前端先配置规则
                throw new IllegalStateException("规则未配置，请先在前端创建默认规则");
            }
            // 开关开启：自动创建默认规则
            rule = buildDefaultRule(deviceId);
            ruleMapper.insert(rule);
        }

        // 2. 原始事件入库（带幂等：deviceId + frameIndex 唯一索引）
        MatingEventRaw raw = toRawEntity(req); //一个装配方法，负责把 DTO 转成数据库实体 MatingEventRaw
        try {
            rawMapper.insert(raw);    // 自增 ID 会回写到 raw.id
            ingestRawSaved.increment();
        } catch (DuplicateKeyException e) {
            /*违反唯一约束（重复的 deviceId + frameIndex），认为是幂等重试
            幂等的关键点：DuplicateKeyException
            你在数据库层做了一个唯一索引，类似：ALTER TABLE mating_events_raw ADD CONSTRAINT uq_raw_device_frame
            UNIQUE (device_id, frame_index);
            */
            ingestDuplicate.increment();
            return "duplicate_raw";
        }

        // 3. 基础过滤（上半区 / 面积 / 宽高比）
        if (!basicFilter(raw, rule)) {
            filterBasicFail.increment();
            return "filtered_basic_fail";
        }
        filterBasicPass.increment();

        // 4. 窗口统计（10s 计数 & 10s 位置方差）
        boolean winOk10s = windowCountCheck(raw, rule);
        if (!winOk10s) {
            window10sFail.increment();
            return "filtered_window_10s_fail";
        }
        window10sPass.increment();

        boolean winOk10sVar = windowVarCheck(raw, rule);
        if (!winOk10sVar) {
            window10sVarFail.increment();
            return "filtered_window_10s_var_fail";
        }
        window10sVarPass.increment();

        // 5. 时空去重（Redis Hash：最近一次有效事件）
        boolean isDup = temporalSpatialDedup(raw, rule);
        if (isDup) {
            dedupSkipped.increment();
            return "dedup_skipped";
        }

        // 6. 写入生效表（effective），并记录通过的原因
        MatingEventEffective eff = new MatingEventEffective();
        eff.setRawEventId(raw.getId());
        eff.setDeviceId(raw.getDeviceId());
        eff.setTs(raw.getTs());
        eff.setReason("PASS_ALL");
        eff.setScreenshotUrl(raw.getScreenshotUrl());
        effectiveMapper.insert(eff);
        effectiveSaved.increment();

        return "effective_saved";
    }

    // ===================== 辅助方法：规则 & 原始事件构造 =====================

    /**
     * 构造一条“默认规则”，用于 autoCreateDefaultRule = true 时自动插入
     */
    private Rule buildDefaultRule(String deviceId) {
        Rule r = new Rule();
        r.setDeviceId(deviceId);
        r.setUpperRatio(0.5);          // 上半区：上半部分
        r.setMinArea(5000);            // 最小像素面积
        r.setMinAspectRatio(0.8);      // 宽高比下界
        r.setMaxAspectRatio(3.0);      // 宽高比上界
        r.setMinCount10s(5);           // 10s 窗口至少 3 次
        r.setMinCount60s(30);           // 60s 窗口至少 8 次
        r.setMaxPositionVar(500.0);    // 位置方差阈值
        r.setDedupTimeSec(20);         // 20s 内
        r.setDedupDistancePx(150.0);   // 150 像素内，认为是同一次行为
        return r;
    }

    /**
     * 把设备侧上报的 IngestEventRequest 转成数据库里的 MatingEventRaw
     */
    private MatingEventRaw toRawEntity(IngestEventRequest req) {
        MatingEventRaw raw = new MatingEventRaw();
        raw.setDeviceId(req.getDeviceId());
        raw.setVideoId(req.getVideoId());
        raw.setFrameIndex(req.getFrameIndex());

        // ISO8601 字符串 -> Instant -> LocalDateTime(UTC)
        Instant instant = Instant.parse(req.getTs());
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        raw.setTs(ldt);

        // bbox
        if (req.getBbox() != null) {
            raw.setBboxX1(req.getBbox().getX1());
            raw.setBboxY1(req.getBbox().getY1());
            raw.setBboxX2(req.getBbox().getX2());
            raw.setBboxY2(req.getBbox().getY2());
        }

        // 中心点
        if (req.getCenter() != null) {
            raw.setCenterX(req.getCenter().getX());
            raw.setCenterY(req.getCenter().getY());
        }

        // 图像尺寸
        if (req.getImgSize() != null) {
            raw.setImgW(req.getImgSize().getW());
            raw.setImgH(req.getImgSize().getH());
        }

        // 置信度 / 对比分类概率
        raw.setYoloConf(req.getYoloConf());
        raw.setContrastiveProb(req.getContrastiveProb());

        // 模型元信息
        if (req.getModel() != null) {
            raw.setModelYolo(req.getModel().getYolo());
            raw.setModelContrastive(req.getModel().getContrastive());
            raw.setModelVersion(req.getModel().getVersion());
        }

        // 截图 URL（可能为空字符串）
        raw.setScreenshotUrl(req.getScreenshotUrl());

        return raw;
    }

    // ===================== 基础过滤 =====================

    /**
     * 基础过滤：上半区、面积、宽高比
     */
    private boolean basicFilter(MatingEventRaw raw, Rule rule) {
        if (raw.getImgH() == null || raw.getImgH() <= 0) return false;
        if (raw.getBboxX1() == null || raw.getBboxX2() == null
                || raw.getBboxY1() == null || raw.getBboxY2() == null) {
            return false;
        }

        Double x1 = raw.getBboxX1();
        Double y1 = raw.getBboxY1();
        Double x2 = raw.getBboxX2();
        Double y2 = raw.getBboxY2();

        Double w = x2 - x1;
        Double h = y2 - y1;
        if (w <= 0 || h <= 0) return false;

        Double area = w * h;
        double aspect = w * 1.0 / h;

        // 上半区：中心点 y 必须在 upper_ratio * img_h 之上
        Double centerY = raw.getCenterY() != null ? raw.getCenterY() : (y1 + y2) / 2.0;
        double upperThreshold = raw.getImgH() * rule.getUpperRatio();
        if (centerY > upperThreshold) {
            return false;
        }

        if (area < rule.getMinArea()) {
            return false;
        }

        if (aspect < rule.getMinAspectRatio() || aspect > rule.getMaxAspectRatio()) {
            return false;
        }

        return true;
    }

    // ===================== 10s 窗口计数 =====================

    /**
     * 10s 窗口计数：使用 Redis ZSet
     * key   = window:10s:{deviceId}
     * score = tsSec（事件秒级时间戳）
     * member= frameIndex
     */
    private boolean windowCountCheck(MatingEventRaw raw, Rule rule) {
        String key = "window:10s:" + raw.getDeviceId();
        long tsSec = raw.getTs().toEpochSecond(ZoneOffset.UTC); //把时间转换成「秒级时间戳」
        long windowStart = tsSec - 10;

        String member = String.valueOf(raw.getFrameIndex());

        // 添加当前事件
        //ZSet 里的结构是：member(frameIndex（哪一帧触发的事件）) + score (时间戳)
        //在 window:10s:设备ID 这个有序集合里放入一个成员 "frameIndex"， 记录这条事件发生时的秒级时间戳
        stringRedisTemplate.opsForZSet().add(key, member, tsSec);


        // 清理 10s 之前的事件 删除这个 ZSet 里所有 score 在 [0, windowStart] 之间的成员
        //这一步是滑动窗口的关键：
        //每来一条新事件，你先插进去，然后清扫掉窗口外的旧事件，这样集合里始终只保留这 10 秒的东西。
        stringRedisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);

        /*
        zCard(key) 返回 ZSet 当前成员的个数（cardinality）：这就是「最近 10 秒内，这个设备上有多少条事件」
        理论上不会是 null，你做了一层兜底：如果 Redis 返回 null，就当 0 处理。
        */
        Long cnt = stringRedisTemplate.opsForZSet().zCard(key);
        if (cnt == null) cnt = 0L;

        /*
        *给这个 key 设置一个 5 分钟的过期时间,注意key是设备号标识；而不是帧数
        * 好处：
            某个设备长时间不再上报事件了，这个 key 会自动在一段时间后消失
            避免 redis 里堆积很多“长期不活跃设备”的窗口数据
            这里不设置也能跑，但会边用边涨；加个 TTL 是比较好的工程习惯。
        * */

        stringRedisTemplate.expire(key, Duration.ofMinutes(5));
        return cnt >= rule.getMinCount10s();
    }

    // ===================== 10s 位置方差 =====================

    /**
     * 10s 位置方差检查：ZSet 存中心点，取出后计算方差
     */
    /**
     * 10s 位置运动模式检查：
     * 目标：识别“在一个小范围内缓慢移动的一对驴”，过滤掉“几乎不动的重叠框误检”
     *
     * 规则思路：
     * 1. 如果 10s 内中心点几乎没动（首尾跨度极小、相邻帧位移极小）→ 判定为重叠误识别，过滤掉（return false）
     * 2. 如果 10s 内中心点位移很大（跨度超出同一对驴的合理范围）→ 可能是不同个体切换/抖动，过滤掉
     * 3. 希望看到的是：10s 内每帧都有一些位移，但整体仍在一个有限区域内 → 认为是“持续 mating 行为”，通过
     */
    private static final double MIN_STEP_PX = 3.0;       // 单步位移 < 3 像素：几乎不动/抖动
    private static final double MIN_TOTAL_SPAN_PX = 5.0; // 整个 10s 首尾跨度 < 5 像素：几乎没动

    private boolean windowVarCheck(MatingEventRaw raw, Rule rule) {
        String key = "window:10s:" + raw.getDeviceId();
        long tsSec = raw.getTs().toEpochSecond(ZoneOffset.UTC);
        long windowStart = tsSec - 10;

        // 当前这一帧的中心点
        Double cx = raw.getCenterX() != null ? raw.getCenterX() : 0;
        Double cy = raw.getCenterY() != null ? raw.getCenterY() : 0;
        String member = cx + ":" + cy;

        // 写入 ZSet + 清理 10s 之前的数据 + 设置 TTL
        stringRedisTemplate.opsForZSet().add(key, member, tsSec);
        stringRedisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
        stringRedisTemplate.expire(key, Duration.ofMinutes(5));

        // 取出这 10s 内的所有点（按时间顺序）
        Set<String> members = stringRedisTemplate.opsForZSet().range(key, 0, -1);
        if (members == null || members.size() < rule.getMinCount10s()) {
            // 样本太少，不做运动模式过滤，直接通过
            return true;
        }

        // 解析为坐标点列表
        List<double[]> points = new ArrayList<>();
        for (String m : members) {
            String[] parts = m.split(":");
            if (parts.length == 2) {
                try {
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    points.add(new double[]{x, y});
                } catch (NumberFormatException ignore) {
                }
            }
        }
        if (points.size() < rule.getMinCount10s()) {
            return true;
        }

        // 计算相邻帧之间的位移 & 整体跨度
        double sumStep = 0.0;
        double maxStep = 0.0;
        int stepCount = 0;

        for (int i = 1; i < points.size(); i++) {
            double dx = points.get(i)[0] - points.get(i - 1)[0];
            double dy = points.get(i)[1] - points.get(i - 1)[1];
            double dist = Math.sqrt(dx * dx + dy * dy);
            sumStep += dist;
            if (dist > maxStep) {
                maxStep = dist;
            }
            stepCount++;
        }

        if (stepCount == 0) {
            return true;
        }

        double avgStep = sumStep / stepCount;

        // 首尾跨度 = 整个 10s 行为的总位移
        double dxSpan = points.get(points.size() - 1)[0] - points.get(0)[0];
        double dySpan = points.get(points.size() - 1)[1] - points.get(0)[1];
        double totalSpan = Math.sqrt(dxSpan * dxSpan + dySpan * dySpan);

        // 利用现有的 dedupDistancePx 作为“最大合理跨度”的上限
        double maxSpanPx = rule.getDedupDistancePx() != null ? rule.getDedupDistancePx() : 200.0;

        // 1）几乎没动：首尾跨度很小 + 最大单步位移也很小 → 判定为重叠误检，过滤掉
        if (totalSpan < MIN_TOTAL_SPAN_PX && maxStep < MIN_STEP_PX) {
            // 10s 里一直堆在一个点附近，模型老是打在同一个位置上 → 认为是假的
            return false;
        }

        // 2）跨度太大：可能是多个个体或大范围抖动 → 过滤掉
        if (totalSpan > maxSpanPx) {
            return false;
        }

        // 3）平均每步位移太小：虽然偶尔动一点点，但整体像原地抖动 → 过滤掉
        if (avgStep < MIN_STEP_PX) {
            return false;
        }

        // 剩下的情况：在一个有限区域内持续移动（“慢慢走动的一对驴”），通过
        return true;
    }


    // ===================== 时空去重 =====================

    /**
     * 时空去重：Redis Hash 保存最近一次“有效事件”的 ts / cx / cy
     * 如果「距离上一次有效事件 时间很近 且 空间很近」，就认为是同一轮行为，这次就不再记一条新的有效事件；
     * 反之，才认为是一次新的 mating episode。
     */
    private boolean temporalSpatialDedup(MatingEventRaw raw, Rule rule) {
        String key = "dedup:last:" + raw.getDeviceId(); //每个设备维护一份自己的“最近一次有效事件”

        Map<Object, Object> last = stringRedisTemplate.opsForHash().entries(key);
        if (last != null && !last.isEmpty()) {
            try {
                //这里做的是：把 Redis Hash 里之前存的那次有效事件还原出来。
                long lastTs = Long.parseLong((String) last.getOrDefault("ts", "0"));
                double lastCx = Integer.parseInt((String) last.getOrDefault("cx", "0"));
                double lastCy = Integer.parseInt((String) last.getOrDefault("cy", "0"));

                //前事件的时间和坐标：
                long curTs = raw.getTs().toEpochSecond(ZoneOffset.UTC);
                Double curCx = raw.getCenterX() != null ? raw.getCenterX() : 0;
                Double curCy = raw.getCenterY() != null ? raw.getCenterY() : 0;


                long dt = curTs - lastTs;
                double dx = curCx - lastCx;
                double dy = curCy - lastCy;
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dt <= rule.getDedupTimeSec() && dist <= rule.getDedupDistancePx()) {
                    // 时间近 + 距离近，认为是同一次行为，跳过
                    return true;
                }
            } catch (Exception ignore) {
            }
        }

        // 更新最近一次有效事件
        Map<String, String> map = new HashMap<>();
        map.put("ts", String.valueOf(raw.getTs().toEpochSecond(ZoneOffset.UTC)));
        map.put("cx", String.valueOf(raw.getCenterX() != null ? raw.getCenterX() : 0));
        map.put("cy", String.valueOf(raw.getCenterY() != null ? raw.getCenterY() : 0));
        stringRedisTemplate.opsForHash().putAll(key, map);
        stringRedisTemplate.expire(key, 1, TimeUnit.HOURS);

        return false;
    }
}
