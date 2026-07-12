package com.pms.sample.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class MergeRequestDTO {
    @NotEmpty(message = "源样件ID列表不能为空")
    private List<Long> sourceSampleIds;

    @NotNull(message = "目标样件ID不能为空")
    private Long targetSampleId;

    private String mergeType;
    private String remark;
}