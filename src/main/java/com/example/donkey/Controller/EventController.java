package com.example.donkey.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.domain.entity.MatingEventRaw;
import com.example.donkey.dto.PageResponse;
import com.example.donkey.mapper.MatingEventEffectiveMapper;
import com.example.donkey.mapper.MatingEventRawMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final MatingEventRawMapper rawMapper;
    private final MatingEventEffectiveMapper effectiveMapper;

    /**
     * 原始事件分页查询（同步版）
     * 按 deviceId 过滤，按时间倒序
     */
    @GetMapping("/raw")
    public PageResponse<MatingEventRaw> listRaw(
            @RequestParam String deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        // MyBatis-Plus 页码从 1 开始，所以 +1
        Page<MatingEventRaw> mpPage = new Page<>(page + 1, size);

        LambdaQueryWrapper<MatingEventRaw> qw = new LambdaQueryWrapper<MatingEventRaw>()
                .eq(MatingEventRaw::getDeviceId, deviceId)
                .orderByDesc(MatingEventRaw::getTs);

        Page<MatingEventRaw> result = rawMapper.selectPage(mpPage, qw);

        PageResponse<MatingEventRaw> resp = new PageResponse<>();
        resp.setContent(result.getRecords());   //当前页的数据列表，给前端的 table 用
        resp.setTotalElements(result.getTotal());   //总记录数，用来算分页组件的总页数、显示“共 N 条”。
        resp.setTotalPages((int) result.getPages());//总页数
        resp.setNumber((int) result.getCurrent() - 1); // 再转回 0-based
        resp.setSize((int) result.getSize());
        return resp;
    }

    /**
     * 有效事件分页查询（同步版）
     */
    @GetMapping("/effective")
    public PageResponse<MatingEventEffective> listEffective(
            @RequestParam String deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<MatingEventEffective> mpPage = new Page<>(page + 1, size);

        LambdaQueryWrapper<MatingEventEffective> qw = new LambdaQueryWrapper<MatingEventEffective>()
                .eq(MatingEventEffective::getDeviceId, deviceId)
                .orderByDesc(MatingEventEffective::getTs);

        Page<MatingEventEffective> result = effectiveMapper.selectPage(mpPage, qw);

        PageResponse<MatingEventEffective> resp = new PageResponse<>();
        resp.setContent(result.getRecords());
        resp.setTotalElements(result.getTotal());
        resp.setTotalPages((int) result.getPages());
        resp.setNumber((int) result.getCurrent() - 1);
        resp.setSize((int) result.getSize());
        return resp;
    }

    /**
     * 删除单条有效事件
     */
    @DeleteMapping("/effective/{id}")
    public ResponseEntity<Void> deleteEffective(@PathVariable Long id) {
        effectiveMapper.deleteById(id);
        // 前端不看返回体，只要 2xx 即可，这里用 204 No Content
        return ResponseEntity.noContent().build();
    }
}
