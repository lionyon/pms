package com.pms.quality.vo;

import com.pms.quality.entity.IncomingInspectionDetail;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class IncomingInspectionVO {

    private Long id;
    private String inspectionCode;
    private String batchNo;
    private String supplierName;
    private String partCode;
    private String partName;
    private Integer batchQuantity;
    private Integer sampleQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private String inspectionResult;
    private String inspector;
    private LocalDate inspectionDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<IncomingInspectionDetail> details;
}