package com.pms.document.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DocumentCheckInDTO {

    @NotNull(message = "文档ID不能为空")
    private Long documentId;

    @NotBlank(message = "版本描述不能为空")
    private String changeDescription;
}