package com.pms.document.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;

@Data
public class DocumentCreateDTO {

    @NotBlank(message = "文档名称不能为空")
    private String docName;

    @NotBlank(message = "文档类型不能为空")
    private String docType;

    private Long folderId;
    private String description;
    private String tags;
    private String creator;
}