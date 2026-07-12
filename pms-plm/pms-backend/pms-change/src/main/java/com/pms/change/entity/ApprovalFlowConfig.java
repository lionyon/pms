package com.pms.change.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_approval_flow_config")
public class ApprovalFlowConfig {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String changeType;
    private String flowName;
    private String processDefinitionKey;
    private String approvalChain;
    private Integer orderNo;
    private String approverRole;
    private String approverUser;
    private Boolean isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}