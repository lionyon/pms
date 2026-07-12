package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold_maintenance")
public class MoldMaintenance {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String maintenanceCode;
    private String maintenanceType;
    private String maintenanceContent;
    private LocalDate planDate;
    private LocalDate actualDate;
    private String maintainer;
    private BigDecimal cost;
    private String status;
    private String result;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}