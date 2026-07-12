package com.pms.document.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentVersionVO {

    private Long id;
    private Long documentId;
    private String versionNumber;
    private String filePath;
    private Long fileSize;
    private String changeDescription;
    private String createdBy;
    private LocalDateTime createTime;
}