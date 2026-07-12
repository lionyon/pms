package com.pms.quality.vo;

import com.pms.quality.entity.TrialInspectionDetail;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TrialInspectionVO {

    private Long id;
    private String inspectionCode;
    private Long moldId;
    private String moldCode;
    private String partCode;
    private String partName;
    private Integer trialShotCount;
    private Integer sampleQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private String inspectionResult;
    private String inspector;
    private LocalDate inspectionDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<TrialInspectionDetail> details;
}