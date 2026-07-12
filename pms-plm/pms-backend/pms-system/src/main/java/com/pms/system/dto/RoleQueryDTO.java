package com.pms.system.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoleQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String roleName;
    private String roleKey;
    private Integer status;
    private long pageNum = 1;
    private long pageSize = 10;
}