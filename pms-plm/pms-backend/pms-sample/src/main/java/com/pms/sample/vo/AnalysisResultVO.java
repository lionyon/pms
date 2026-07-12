package com.pms.sample.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AnalysisResultVO {
    private Long analysisId;
    private String analysisType;
    private String configName;
    private Integer totalSamples;
    private Integer totalGroups;
    private String reportCode;
    private List<SampleResult> results;
    private List<GroupResult> groups;

    @Data
    public static class SampleResult {
        private Long sampleId;
        private String sampleCode;
        private String sampleName;
        private BigDecimal labL;
        private BigDecimal labA;
        private BigDecimal labB;
        private BigDecimal deltaL;
        private BigDecimal deltaA;
        private BigDecimal deltaB;
        private BigDecimal deltaE;
        private String result;
        private Long groupId;
    }

    @Data
    public static class GroupResult {
        private Long groupId;
        private List<Long> sampleIds;
        private List<String> sampleCodes;
        private Integer count;
    }
}