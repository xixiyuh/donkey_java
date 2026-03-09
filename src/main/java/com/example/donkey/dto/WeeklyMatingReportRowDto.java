package com.example.donkey.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class WeeklyMatingReportRowDto {
    @ExcelProperty("设备ID")
    private String deviceId;

    @ExcelProperty("日期")
    @DateTimeFormat(style = "yyyy-MM-dd")
    private LocalDate date;

    @ExcelProperty("有效配种次数")
    private Long count;
}
