package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold")
public class Mold {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String moldCode;
    private String moldName;
    private String moldType;
    private String specification;
    private String material;
    private Integer cavityCount;
    private String lifecycleStatus;
    private Integer lifecycleStage;
    private BigDecimal moldCost;
    private String manufacturer;
    private LocalDate manufactureDate;
    private LocalDate acceptanceDate;
    private LocalDate scrapDate;
    private Integer designedShotCount;
    private Integer currentShotCount;
    private Integer maintenanceCycle;
    private String location;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}