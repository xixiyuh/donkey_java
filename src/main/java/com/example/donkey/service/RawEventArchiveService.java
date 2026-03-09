package com.example.donkey.service;

import com.example.donkey.mapper.MatingEventRawMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class RawEventArchiveService {
    private  final MatingEventRawMapper rawHotMapper;
    @Scheduled(cron = "0 0 2 * * ?")
    public void archiveOldEvents() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(90);
        // 1. 计算“30 天前的那一天”
        LocalDate targetDay = LocalDate.now().minusDays(90);
        LocalDateTime start = targetDay.atStartOfDay();          // 00:00:00
        LocalDateTime end   = targetDay.plusDays(1).atStartOfDay(); // 次日 00:00:00

        log.info("Start archive raw events for day: {}", targetDay);

        // 2. 先插入归档表
        int inserted = rawHotMapper.insertRangeToArchive(start, end);
        // 3. 再从热表删除
        int deleted  = rawHotMapper.deleteRangeFromHot(start, end);

        log.info("Archive done for {}: inserted={}, deleted={}", targetDay, inserted, deleted);

        // 可以顺便打个日志 + 指标
         log.info("Raw archive done, inserted={}, deleted={}, cutoff={}", inserted, deleted, cutoff);
    }

}
