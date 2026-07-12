package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold_spare_part")
public class MoldSparePart {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String sparePartCode;
    private String sparePartName;
    private String specification;
    private String material;
    private Integer stockQuantity;
    private Integer minStockQuantity;
    private BigDecimal unitPrice;
    private String supplier;
    private String location;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}