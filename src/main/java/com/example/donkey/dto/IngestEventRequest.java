package com.example.donkey.dto;


import lombok.Data;

@Data
public class IngestEventRequest {

    private String deviceId;
    private String videoId;
    private long frameIndex;
    private String ts; // ISO8601 字符串

    private double yoloConf;
    private double contrastiveProb;

    private BBoxDto bbox;
    private CenterDto center;
    private ImgSizeDto imgSize;
    private ModelInfoDto model;

    private String screenshotUrl; // 可选：MinIO 预签名 URL
}
