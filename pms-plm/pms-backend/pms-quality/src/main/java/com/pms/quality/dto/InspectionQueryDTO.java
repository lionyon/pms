package com.pms.quality.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class InspectionQueryDTO {

    private String inspectionType;
    private String inspectionCode;
    private String partCode;
    private String inspectionResult;
    private LocalDate inspectionDateStart;
    private LocalDate inspectionDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}