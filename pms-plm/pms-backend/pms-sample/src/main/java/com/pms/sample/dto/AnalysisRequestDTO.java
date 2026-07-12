package com.pms.sample.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class AnalysisRequestDTO {
    @NotEmpty(message = "样件ID列表不能为空")
    private List<Long> sampleIds;
    private Long configId;
    private String analysisType;
    private Long baseSampleId;
}