package com.example.donkey.domain.entity;



import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@TableName("mating_events_effective")
@Getter
@Setter
public class MatingEventEffective {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("raw_event_id")
    private Long rawEventId;

    @TableField("device_id")
    private String deviceId;

    @TableField("ts")
    private LocalDateTime ts;

    @TableField("reason")
    private String reason;

    @TableField("screenshot_url")
    private String screenshotUrl;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
