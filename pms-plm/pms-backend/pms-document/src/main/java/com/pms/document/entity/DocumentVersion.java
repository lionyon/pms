package com.pms.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_document_version")
public class DocumentVersion {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long documentId;
    private String versionNumber;
    private String filePath;
    private Long fileSize;
    private String changeDescription;
    private String createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}