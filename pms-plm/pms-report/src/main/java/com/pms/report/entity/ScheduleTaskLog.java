package com.pms.report.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("schedule_task_log")
public class ScheduleTaskLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String taskName;
    private Integer status;
    private String result;
    private Long duration;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
