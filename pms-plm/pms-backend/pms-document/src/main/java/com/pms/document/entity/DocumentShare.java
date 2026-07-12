package com.pms.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_document_share")
public class DocumentShare {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long documentId;
    private String sharedBy;
    private String sharedTo;
    private String permission;
    private String shareLink;
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}