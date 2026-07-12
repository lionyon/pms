package com.pms.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_document")
public class Document {

    @TableId(type = IdType.ASSIGN_ID)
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

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}