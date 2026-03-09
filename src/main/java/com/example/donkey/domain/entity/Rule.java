package com.example.donkey.domain.entity;


import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;


import java.time.LocalDateTime;


@Data
@TableName("rules")
@Getter
@Setter
public class Rule {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("device_id")
    private String deviceId;

    @TableField("upper_ratio")
    private Double upperRatio;

    @TableField("min_area")
    private Integer minArea;

    @TableField("min_aspect_ratio")
    private Double minAspectRatio;

    @TableField("max_aspect_ratio")
    private Double maxAspectRatio;

    @TableField("min_count_10s")
    private Integer minCount10s;

    @TableField("min_count_60s")
    private Integer minCount60s;

    @TableField("max_position_var")
    private Double maxPositionVar;

    @TableField("dedup_time_sec")
    private Integer dedupTimeSec;

    @TableField("dedup_distance_px")
    private Double dedupDistancePx;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    public static Rule defaultFor(String deviceId) {
        Rule r = new Rule();
        r.setDeviceId(deviceId);
        // 其他字段都用上面的默认值
        return r;
    }
}
