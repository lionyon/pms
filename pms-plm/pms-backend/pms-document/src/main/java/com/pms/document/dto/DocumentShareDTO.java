package com.pms.document.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class DocumentShareDTO {

    @NotNull(message = "文档ID不能为空")
    private Long documentId;

    @NotBlank(message = "分享对象不能为空")
    private String sharedTo;

    private String permission;
    private LocalDateTime expireTime;
}