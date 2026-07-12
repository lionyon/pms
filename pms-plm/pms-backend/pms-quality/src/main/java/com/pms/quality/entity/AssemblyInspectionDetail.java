package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_assembly_inspection_detail")
public class AssemblyInspectionDetail {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long inspectionId;
    private String inspectionItem;
    private String standardValue;
    private String actualValue;
    private String result;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}