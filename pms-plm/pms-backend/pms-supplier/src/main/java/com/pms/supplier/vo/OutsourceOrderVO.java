package com.pms.supplier.vo;

import com.pms.supplier.entity.OutsourceAcceptance;
import com.pms.supplier.entity.OutsourceDeliveryTracking;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OutsourceOrderVO {

    private Long id;
    private String orderCode;
    private Long supplierId;
    private String supplierName;
    private String partCode;
    private String partName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private LocalDate orderDate;
    private LocalDate expectedDeliveryDate;
    private LocalDate actualDeliveryDate;
    private String status;
    private Integer progress;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<OutsourceAcceptance> acceptances;
    private List<OutsourceDeliveryTracking> deliveries;
}