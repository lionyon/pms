package com.pms.project.dto;

import lombok.Data;

@Data
public class ProjectMemberDTO {
    private Long userId;
    private String userName;
    private String role;
    private String department;
}