package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class MoldQueryDTO {

    private String moldCode;
    private String moldName;
    private String moldType;
    private String lifecycleStatus;
    private Integer lifecycleStage;
    private String manufacturer;
    private LocalDate manufactureDateStart;
    private LocalDate manufactureDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}