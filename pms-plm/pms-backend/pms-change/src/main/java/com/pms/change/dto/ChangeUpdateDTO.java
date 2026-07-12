package com.pms.change.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ChangeUpdateDTO {

    @NotNull(message = "变更ID不能为空")
    private Long id;

    private String title;
    private String description;
    private String reason;
    private String remark;
}