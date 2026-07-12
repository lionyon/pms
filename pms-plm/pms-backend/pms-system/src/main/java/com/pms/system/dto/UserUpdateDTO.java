package com.pms.system.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class UserUpdateDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotNull(message = "用户ID不能为空")
    private Long id;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
    private Long deptId;
    private List<Long> roleIds;
}