package com.pms.supplier.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SupplierCreateDTO {

    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;

    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    @NotBlank(message = "供应商类型不能为空")
    private String supplierType;

    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private String address;
    private String businessScope;
    private String qualification;
    private String remark;
}