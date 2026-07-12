package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_mold_product")
public class MoldProduct {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String productCode;
    private String productName;
    private String partCode;
    private String partName;
    private Integer quantity;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}