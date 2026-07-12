package com.pms.change.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_change_approval")
public class ChangeApproval {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long changeId;
    private String taskId;
    private String approver;
    private String approveResult;
    private String approveComment;
    private LocalDateTime approveTime;
    private Integer approveOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}