package com.pms.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

@Data
public class RoleCreateDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotBlank(message = "角色名称不能为空")
    private String roleName;
    @NotBlank(message = "角色标识不能为空")
    private String roleKey;
    private Integer roleSort;
    private Integer status;
    private String remark;
    private List<Long> menuIds;
}