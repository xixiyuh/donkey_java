package com.example.donkey.Controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.donkey.domain.entity.FarmSite;
import com.example.donkey.dto.PageResponse;
import com.example.donkey.service.FarmSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 场地管理 REST 接口
 */
@RestController
@RequestMapping("/api/v1/sites")
@RequiredArgsConstructor
public class FarmSiteController {

    private final FarmSiteService farmSiteService;

    /** 新建场地 */
    @PostMapping
    public FarmSite create(@RequestBody FarmSite input) {
        return farmSiteService.create(input);
    }

    /** 查询单个场地 */
    @GetMapping("/{id}")
    public FarmSite getById(@PathVariable Long id) {
        return farmSiteService.getById(id);
    }

    /** 分页列表 */
    @GetMapping
    public PageResponse<FarmSite> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword
    ) {
        Page<FarmSite> p = farmSiteService.page(keyword, page, size);

        PageResponse<FarmSite> resp = new PageResponse<>();
        resp.setContent(p.getRecords());
        resp.setTotalElements(p.getTotal());
        resp.setTotalPages((int) p.getPages());
        resp.setNumber((int) p.getCurrent() - 1);
        resp.setSize((int) p.getSize());
        resp.setFirst(p.getCurrent() == 1);
        resp.setLast(p.getCurrent() >= p.getPages());
        return resp;
    }

    /** 更新场地 */
    @PutMapping("/{id}")
    public FarmSite update(@PathVariable Long id,
                           @RequestBody FarmSite input) {
        return farmSiteService.update(id, input);
    }

    /** 删除场地 */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        farmSiteService.delete(id);
    }
}
