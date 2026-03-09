package com.example.donkey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.donkey.domain.entity.Device;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备 Mapper：用 MyBatis-Plus 做通用 CRUD
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {
}
