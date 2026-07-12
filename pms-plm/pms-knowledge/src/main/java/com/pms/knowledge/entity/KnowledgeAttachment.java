package com.pms.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_attachment")
public class KnowledgeAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Long createBy;
}