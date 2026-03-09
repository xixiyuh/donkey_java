package com.example.donkey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.donkey.domain.entity.MatingEventRaw;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface MatingEventRawMapper extends BaseMapper<MatingEventRaw> {
    // 把 1 个月之前的数据插入归档表

    int insertRangeToArchive(@Param("start") LocalDateTime start,
                             @Param("end") LocalDateTime end);

    int deleteRangeFromHot(@Param("start") LocalDateTime start,
                           @Param("end") LocalDateTime end);
}
