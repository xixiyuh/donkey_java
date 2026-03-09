package com.example.donkey.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.donkey.domain.entity.FarmSite;
import com.example.donkey.mapper.FarmSiteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 场地管理 Service
 */
@Service
@RequiredArgsConstructor
public class FarmSiteService {

    private final FarmSiteMapper farmSiteMapper;

    /** 新建场地 */
    public FarmSite create(FarmSite input) {
        input.setId(null);
        LocalDateTime now = LocalDateTime.now();
        input.setCreatedAt(now);
        input.setUpdatedAt(now);
        farmSiteMapper.insert(input);
        return input;
    }

    /** 根据 ID 查询 */
    public FarmSite getById(Long id) {
        return farmSiteMapper.selectById(id);
    }

    /** 分页查询（按名称模糊搜索） */
    public Page<FarmSite> page(String keyword, int page, int size) {
        Page<FarmSite> mpPage = new Page<>(page + 1, size);
        LambdaQueryWrapper<FarmSite> qw = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {
            qw.like(FarmSite::getName, keyword);
        }

        qw.orderByDesc(FarmSite::getCreatedAt);
        return farmSiteMapper.selectPage(mpPage, qw);
    }

    /** 更新场地 */
    public FarmSite update(Long id, FarmSite input) {
        FarmSite db = farmSiteMapper.selectById(id);
        if (db == null) {
            return null;
        }
        db.setName(input.getName());
        db.setLocation(input.getLocation());
        db.setRemark(input.getRemark());
        db.setUpdatedAt(LocalDateTime.now());
        farmSiteMapper.updateById(db);
        return db;
    }

    /** 删除场地 */
    public void delete(Long id) {
        farmSiteMapper.deleteById(id);
    }
}
