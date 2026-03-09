package com.example.donkey.domain.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@TableName("mating_events_raw_archive")
@Getter
@Setter
public class MatingEventRawArchive {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("device_id")
    private String deviceId;

    @TableField("video_id")
    private String videoId;

    @TableField("frame_index")
    private Long frameIndex;

    @TableField("ts")
    private LocalDateTime ts;

    @TableField("yolo_conf")
    private Double yoloConf;

    @TableField("contrastive_prob")
    private Double contrastiveProb;

    @TableField("bbox_x1")
    private Double bboxX1;

    @TableField("bbox_y1")
    private Double bboxY1;

    @TableField("bbox_x2")
    private Double bboxX2;

    @TableField("bbox_y2")
    private Double bboxY2;

    @TableField("center_x")
    private Double centerX;

    @TableField("center_y")
    private Double centerY;

    @TableField("img_w")
    private Double imgW;

    @TableField("img_h")
    private Double imgH;

    @TableField("model_yolo")
    private String modelYolo;

    @TableField("model_contrastive")
    private String modelContrastive;

    @TableField("model_version")
    private String modelVersion;

    @TableField("screenshot_url")
    private String screenshotUrl;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
