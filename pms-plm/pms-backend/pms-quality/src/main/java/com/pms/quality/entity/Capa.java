package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_capa")
public class Capa {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String capaCode;
    private Long ncrId;
    private String ncrCode;
    private String actionType;
    private String description;
    private String rootCause;
    private String correctiveAction;
    private String preventiveAction;
    private String responsiblePerson;
    private String status;
    private LocalDate planDate;
    private LocalDate completeDate;
    private String verificationResult;
    private String verifier;
    private LocalDate verificationDate;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}