package com.pms.project.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskVO {
    private Long id;
    private Long projectId;
    private Long parentId;
    private String taskCode;
    private String taskName;
    private String taskType;
    private String status;
    private Integer priority;
    private Double progress;
    private Integer sortOrder;
    private Long assigneeId;
    private String assigneeName;
    private String department;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Integer estimatedHours;
    private Integer actualHours;
    private String description;
    private String remark;
    private Integer level;
    private List<TaskVO> children;
    private List<TaskAttachmentVO> attachments;
    private List<TaskCommentVO> comments;
    private LocalDateTime createTime;
    private String createBy;

    @Data
    public static class TaskAttachmentVO {
        private Long id;
        private String fileName;
        private String filePath;
        private Long fileSize;
    }

    @Data
    public static class TaskCommentVO {
        private Long id;
        private String content;
        private Long userId;
        private String userName;
        private Long replyTo;
        private String replyToName;
        private LocalDateTime createTime;
    }
}