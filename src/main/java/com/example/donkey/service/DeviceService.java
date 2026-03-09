package com.example.donkey.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.donkey.domain.entity.Device;
import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.domain.entity.MatingEventRaw;
import com.example.donkey.mapper.DeviceMapper;
import com.example.donkey.mapper.MatingEventEffectiveMapper;
import com.example.donkey.mapper.MatingEventRawMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final MatingEventRawMapper rawMapper;
    private final MatingEventEffectiveMapper effectiveMapper;
    private final DeviceMapper deviceMapper;

    public List<String> listAllDeviceIds() {
        QueryWrapper<MatingEventRaw> rawQw = new QueryWrapper<>();
        rawQw.select("DISTINCT device_id");
        List<MatingEventRaw> rawList = rawMapper.selectList(rawQw);

        QueryWrapper<MatingEventEffective> effQw = new QueryWrapper<>();
        effQw.select("DISTINCT device_id");
        List<MatingEventEffective> effList = effectiveMapper.selectList(effQw);

        Set<String> deviceIds = new HashSet<>();
        deviceIds.addAll(
                rawList.stream()
                        .map(MatingEventRaw::getDeviceId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()));
        deviceIds.addAll(
                effList.stream()
                        .map(MatingEventEffective::getDeviceId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()));

        return deviceIds.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /** 创建设备 */
    public Device create(Device input) {
        input.setId(null);  // 确保走自增
        LocalDateTime now = LocalDateTime.now();
        input.setCreatedAt(now);
        input.setUpdatedAt(now);

        deviceMapper.insert(input);
        return input;
    }

    /** 根据主键 ID 查询 */
    public Device getById(Long id) {
        return deviceMapper.selectById(id);
    }

    /** 根据业务 deviceId 查询（比如前端载入设备时用） */
    public Device getByDeviceId(String deviceId) {
        return deviceMapper.selectOne(
                new LambdaQueryWrapper<Device>()
                        .eq(Device::getDeviceId, deviceId)
        );
    }

    /**
     * 分页查询设备列表，支持简单关键字搜索（设备名 / deviceId 模糊匹配）
     */
    public Page<Device> page(String keyword, int page, int size) {
        Page<Device> mpPage = new Page<>(page + 1, size); // MyBatis-Plus 页码从 1 开始

        LambdaQueryWrapper<Device> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(Device::getName, keyword)
                    .or()
                    .like(Device::getDeviceId, keyword);
        }

        qw.orderByDesc(Device::getCreatedAt);

        return deviceMapper.selectPage(mpPage, qw);
    }

    /** 更新设备（按主键 ID） */
    public Device update(Long id, Device input) {
        Device db = deviceMapper.selectById(id);
        if (db == null) {
            return null;
        }
        // 按需要更新的字段覆盖
        db.setName(input.getName());
        db.setModel(input.getModel());
        db.setLocation(input.getLocation());
        db.setRemark(input.getRemark());
        db.setUpdatedAt(LocalDateTime.now());

        deviceMapper.updateById(db);
        return db;
    }

    /** 删除设备 */
    public void delete(Long id) {
        deviceMapper.deleteById(id);
    }
}
