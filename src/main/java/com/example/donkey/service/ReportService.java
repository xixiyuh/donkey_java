package com.example.donkey.service;

import com.example.donkey.dto.WeeklyMatingReportRowDto;
import com.example.donkey.mapper.MatingEventEffectiveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final MatingEventEffectiveMapper effectiveMapper;

    /**
     * 查询“本周”（周一到当前）的配种统计
     */
    public List<WeeklyMatingReportRowDto> queryCurrentWeekStats() {
        LocalDate today = LocalDate.now();

        // 把这周的“周一”算出来（周一 = 1, 周日 = 7）
        int dayOfWeek = today.getDayOfWeek().getValue();
        LocalDate monday = today.minusDays(dayOfWeek - 1L);

        LocalDateTime start = monday.atStartOfDay();
        LocalDateTime end   = today.plusDays(1).atStartOfDay();  // 截到明天 0 点

        return effectiveMapper.selectWeeklyStats(start, end);
    }
}
