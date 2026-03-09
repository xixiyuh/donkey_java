package com.example.donkey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.dto.WeeklyMatingReportRowDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MatingEventEffectiveMapper extends BaseMapper<MatingEventEffective> {
    @Select("""
        SELECT 
            device_id    AS deviceId,
            DATE(ts)     AS date,
            COUNT(*)     AS count
        FROM mating_events_effective
        WHERE ts >= #{start} AND ts < #{end}
        GROUP BY device_id, DATE(ts)
        ORDER BY device_id, DATE(ts)
    """)
    List<WeeklyMatingReportRowDto> selectWeeklyStats(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}