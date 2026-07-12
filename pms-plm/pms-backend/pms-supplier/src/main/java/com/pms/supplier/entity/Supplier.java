package com.pms.supplier.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_supplier")
public class Supplier {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String supplierCode;
    private String supplierName;
    private String supplierType;
    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private String address;
    private String businessScope;
    private String qualification;
    private BigDecimal score;
    private Integer rank;
    private String status;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}