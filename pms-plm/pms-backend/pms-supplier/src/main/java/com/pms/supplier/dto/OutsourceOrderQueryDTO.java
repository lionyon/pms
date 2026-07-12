package com.pms.supplier.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class OutsourceOrderQueryDTO {

    private String orderCode;
    private Long supplierId;
    private String status;
    private LocalDate orderDateStart;
    private LocalDate orderDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}