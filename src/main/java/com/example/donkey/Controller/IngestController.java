package com.example.donkey.Controller;

import com.example.donkey.dto.IngestEventRequest;
import com.example.donkey.service.IngestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/ingest")
@RequiredArgsConstructor
public class IngestController {

    private final IngestService ingestService;

    /**
     * 设备上报 mating 事件入口(YOLO + 对比分类跑完之后，把结果封成一条 JSON 往这里丢。)
     * @RequestBody IngestEventRequest request 把设备发来的 JSON 反序列化 成一个 Java DTO
     *
     */
    @PostMapping("/mating-events")
    public ResponseEntity<Map<String, Object>> ingest(@RequestBody IngestEventRequest request) {
        String reason = ingestService.ingest(request);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("reason", reason);  // 比如 "effective_saved" / "filtered_window_10s_fail" 等

        return ResponseEntity.ok(resp);
    }
}
