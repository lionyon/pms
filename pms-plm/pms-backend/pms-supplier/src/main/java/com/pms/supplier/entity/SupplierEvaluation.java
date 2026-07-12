package com.pms.supplier.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_supplier_evaluation")
public class SupplierEvaluation {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long supplierId;
    private String evaluationCode;
    private LocalDate evaluationDate;
    private BigDecimal qualityScore;
    private BigDecimal deliveryScore;
    private BigDecimal serviceScore;
    private BigDecimal priceScore;
    private BigDecimal totalScore;
    private String evaluator;
    private String evaluationContent;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}