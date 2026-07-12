package com.pms.supplier.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_outsource_acceptance")
public class OutsourceAcceptance {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;
    private String acceptanceCode;
    private LocalDate acceptanceDate;
    private Integer acceptanceQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private BigDecimal acceptanceRate;
    private String inspector;
    private String acceptanceResult;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}