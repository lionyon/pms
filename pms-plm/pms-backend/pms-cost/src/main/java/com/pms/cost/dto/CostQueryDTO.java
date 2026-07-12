package com.pms.cost.dto;

import lombok.Data;

@Data
public class CostQueryDTO {

    private String costType;
    private String productCode;
    private String partCode;
    private String costPeriod;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}