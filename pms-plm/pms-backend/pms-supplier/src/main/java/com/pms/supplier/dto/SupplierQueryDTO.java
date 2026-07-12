package com.pms.supplier.dto;

import lombok.Data;

@Data
public class SupplierQueryDTO {

    private String supplierCode;
    private String supplierName;
    private String supplierType;
    private String status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}