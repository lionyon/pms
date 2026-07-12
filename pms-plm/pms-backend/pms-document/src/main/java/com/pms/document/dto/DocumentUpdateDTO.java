package com.pms.document.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DocumentUpdateDTO {

    @NotNull(message = "文档ID不能为空")
    private Long id;

    private String docName;
    private String docType;
    private Long folderId;
    private String description;
    private String tags;
}