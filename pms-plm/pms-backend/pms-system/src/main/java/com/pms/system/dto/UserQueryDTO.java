package com.pms.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class UserQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private String nickname;
    private String phone;
    private Integer status;
    private Long deptId;
    private long pageNum = 1;
    private long pageSize = 10;
}