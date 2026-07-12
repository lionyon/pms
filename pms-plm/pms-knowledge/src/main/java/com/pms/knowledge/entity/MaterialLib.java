package com.pms.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("material_lib")
public class MaterialLib {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String materialNo;
    private String materialName;
    private String materialType;
    private String density;
    private String price;
    private String supplier;
    private String description;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    private Long createBy;
    private Long updateBy;
}