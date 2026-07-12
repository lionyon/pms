package com.pms.supplier.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class SupplierContactDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    private String position;
    private String phone;
    private String email;
    private String wechat;
    private Boolean isPrimary;
    private String remark;
}