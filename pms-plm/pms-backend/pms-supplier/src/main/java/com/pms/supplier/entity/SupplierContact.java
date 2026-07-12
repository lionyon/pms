package com.pms.supplier.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_supplier_contact")
public class SupplierContact {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long supplierId;
    private String contactName;
    private String position;
    private String phone;
    private String email;
    private String wechat;
    private Boolean isPrimary;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}