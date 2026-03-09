package com.example.donkey.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 养殖场场地：比如“东圈 A 区”、“西圈产房”等
 */
@Data
@TableName("farm_site")
public class FarmSite {

    /** 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 场地名称，如：东圈 A 区 */
    private String name;

    /** 地理位置 / 描述，如：XX 养殖场 北面 */
    private String location;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
