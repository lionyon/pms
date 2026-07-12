package com.pms.sample.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SampleMergeVO {
    private Long id;
    private String mergeCode;
    private String mergeName;
    private String mergeType;
    private List<String> sourceSampleCodes;
    private String targetSampleCode;
    private Integer sourceCount;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private String createBy;
}