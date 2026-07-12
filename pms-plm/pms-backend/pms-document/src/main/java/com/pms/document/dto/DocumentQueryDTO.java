package com.pms.document.dto;

import lombok.Data;

@Data
public class DocumentQueryDTO {

    private String docCode;
    private String docName;
    private String docType;
    private String status;
    private Long folderId;
    private String keyword;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}