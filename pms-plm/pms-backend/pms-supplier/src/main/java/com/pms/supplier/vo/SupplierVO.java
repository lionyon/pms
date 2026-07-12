package com.pms.supplier.vo;

import com.pms.supplier.entity.SupplierContact;
import com.pms.supplier.entity.SupplierEvaluation;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SupplierVO {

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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<SupplierContact> contacts;
    private List<SupplierEvaluation> evaluations;
}