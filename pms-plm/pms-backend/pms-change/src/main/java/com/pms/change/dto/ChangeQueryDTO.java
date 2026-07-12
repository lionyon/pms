package com.pms.change.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ChangeQueryDTO {

    private String changeCode;
    private String changeType;
    private String status;
    private String applicant;
    private LocalDate applyDateStart;
    private LocalDate applyDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}