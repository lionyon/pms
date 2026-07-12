package com.pms.change.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_change_order")
public class ChangeOrder {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String changeCode;
    private String changeType;
    private String title;
    private String description;
    private String reason;
    private String status;
    private String applicant;
    private LocalDate applyDate;
    private String processInstanceId;
    private String currentApprover;
    private LocalDate implementDate;
    private String implementResult;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}