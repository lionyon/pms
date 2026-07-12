package com.pms.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_document_approval")
public class DocumentApproval {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long documentId;
    private String approver;
    private String approveResult;
    private String approveComment;
    private LocalDateTime approveTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}