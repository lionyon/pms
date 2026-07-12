package com.pms.sample.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DimensionCompareVO {
    private Long sampleId1;
    private String sampleCode1;
    private String sampleName1;
    private Long sampleId2;
    private String sampleCode2;
    private String sampleName2;
    private BigDecimal deltaL;
    private BigDecimal deltaA;
    private BigDecimal deltaB;
    private BigDecimal deltaE;
    private String result;
    private boolean pass;
}