package com.example.donkey.Controller;

import com.alibaba.excel.EasyExcel;
import com.example.donkey.dto.WeeklyMatingReportRowDto;
import com.example.donkey.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/weekly")
    public void exportWeeklyReport(HttpServletResponse response) throws IOException {
        // 1. 查询本周统计数据
        List<WeeklyMatingReportRowDto> rows = reportService.queryCurrentWeekStats();

        // 2. 设置响应头，告诉浏览器是一个 Excel 文件
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("本周配种统计", StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition",
                "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 3. 用 EasyExcel 写到输出流
        EasyExcel.write(response.getOutputStream(), WeeklyMatingReportRowDto.class)
                .sheet("本周配种统计")
                .doWrite(rows);
    }
}
