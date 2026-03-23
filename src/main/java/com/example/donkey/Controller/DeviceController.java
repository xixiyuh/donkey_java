package com.example.donkey.Controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.donkey.domain.entity.Device;
import com.example.donkey.dto.PageResponse;
import com.example.donkey.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    /** 新建设备 */
    @PostMapping
    public Device create(@RequestBody Device input) {
        return deviceService.create(input);
    }

    /** 根据主键 ID 查询单个设备 */
    @GetMapping("/{id}")
    public Device getById(@PathVariable Long id) {
        return deviceService.getById(id);
    }

    /**
     * 分页查询设备列表
     * GET /api/v1/devices?page=0&size=20&keyword=rk3588
     */
    @GetMapping
    public PageResponse<Device> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword
    ) {
        Page<Device> p = deviceService.page(keyword, page, size);

        PageResponse<Device> resp = new PageResponse<>();
        resp.setContent(p.getRecords());
        resp.setTotalElements(p.getTotal());
        resp.setTotalPages((int) p.getPages());
        resp.setNumber((int) p.getCurrent() - 1);
        resp.setSize((int) p.getSize());
        resp.setFirst(p.getCurrent() == 1);
        resp.setLast(p.getCurrent() >= p.getPages());
        return resp;
    }

    /** 更新设备（按主键） */
    @PutMapping("/{id}")
    public Device update(@PathVariable Long id,
                         @RequestBody Device input) {
        return deviceService.update(id, input);
    }

    /** 删除设备 */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        deviceService.delete(id);
    }
}

