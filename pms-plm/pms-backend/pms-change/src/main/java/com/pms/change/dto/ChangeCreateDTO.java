package com.pms.change.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ChangeCreateDTO {

    @NotBlank(message = "变更类型不能为空")
    private String changeType;

    @NotBlank(message = "变更标题不能为空")
    private String title;

    @NotBlank(message = "变更描述不能为空")
    private String description;

    private String reason;
    private String applicant;
    private List<ChangeAffectedItemDTO> affectedItems;
    private String remark;
}