package com.pms.system.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeptQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String deptName;
    private Integer status;
}