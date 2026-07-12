package com.pms.document.vo;

import com.pms.document.entity.DocumentApproval;
import com.pms.document.entity.DocumentVersion;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DocumentVO {

    private Long id;
    private String docCode;
    private String docName;
    private String docType;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private String minioBucket;
    private String minioObjectName;
    private Long folderId;
    private String status;
    private String currentVersion;
    private String checkedOutBy;
    private Boolean isCheckedOut;
    private String creator;
    private String description;
    private String tags;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<DocumentVersion> versions;
    private List<DocumentApproval> approvals;
    private String previewUrl;
}