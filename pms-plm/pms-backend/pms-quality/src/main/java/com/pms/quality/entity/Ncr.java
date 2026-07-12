package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_ncr")
public class Ncr {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String ncrCode;
    private String ncrType;
    private String source;
    private String sourceId;
    private String productCode;
    private String productName;
    private String defectDescription;
    private String severity;
    private String rootCause;
    private String disposition;
    private String responsiblePerson;
    private String status;
    private String handler;
    private LocalDate createDate;
    private LocalDate dueDate;
    private LocalDate closeDate;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}