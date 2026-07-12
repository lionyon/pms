package com.pms.sample.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SampleQueryDTO {
    private String sampleCode;
    private String sampleName;
    private String sampleType;
    private String material;
    private String status;
    private Long productId;
    private String supplier;
    private LocalDate producedDateStart;
    private LocalDate producedDateEnd;
    private LocalDate receivedDateStart;
    private LocalDate receivedDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}