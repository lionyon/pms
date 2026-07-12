package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_mold_project")
public class MoldProject {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String projectCode;
    private String projectName;
    private String productCode;
    private String productName;
    private String relationType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}