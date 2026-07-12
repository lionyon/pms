package com.pms.report.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dashboard_config")
public class DashboardConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String configKey;
    private String configValue;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
