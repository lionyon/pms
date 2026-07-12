package com.pms.sample.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class AnalysisConfigDTO {
    private Long id;
    @NotBlank(message = "配置名称不能为空")
    private String configName;
    private String configType;
    private BigDecimal toleranceL;
    private BigDecimal toleranceA;
    private BigDecimal toleranceB;
    private BigDecimal toleranceDeltaE;
    private String lightSource;
    private String observer;
    private String remark;
    private Integer status;
}