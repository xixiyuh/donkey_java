package com.example.donkey.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备表
 * 代表一个前端/边缘侧的摄像头 + 算法节点，如 rk3588-demo
 */
@Data
@TableName("devices")
public class Device {

    /** 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务上的设备 ID，比如：rk3588-demo */
    private String deviceId;

    /** 设备展示名，比如：东圈摄像头1 */
    private String name;

    /** 型号 / 硬件信息，如 RK3588 + YOLOv8 */
    private String model;

    /** 安装位置简单描述，如：东圈A区 */
    private String location;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
