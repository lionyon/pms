package com.pms.project.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjectVO {
    private Long id;
    private String projectCode;
    private String projectName;
    private String projectType;
    private String status;
    private Integer priority;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private String customerName;
    private String department;
    private Long managerId;
    private String managerName;
    private Double progress;
    private String remark;
    private List<ProjectMemberVO> members;
    private List<ProjectProductVO> products;
    private Integer taskCount;
    private Integer completedTaskCount;
    private LocalDateTime createTime;
    private String createBy;

    @Data
    public static class ProjectMemberVO {
        private Long id;
        private Long userId;
        private String userName;
        private String role;
        private String department;
    }

    @Data
    public static class ProjectProductVO {
        private Long id;
        private Long productId;
        private String productName;
        private String productCode;
    }
}