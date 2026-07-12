package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold_part")
public class MoldPart {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String partCode;
    private String partName;
    private String partType;
    private String material;
    private String specification;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String supplier;
    private LocalDate installDate;
    private LocalDate replaceDate;
    private Integer maxLifeCount;
    private Integer currentLifeCount;
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}