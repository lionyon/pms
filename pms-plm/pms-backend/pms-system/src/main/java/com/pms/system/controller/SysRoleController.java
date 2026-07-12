package com.pms.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.dto.RoleCreateDTO;
import com.pms.system.dto.RoleQueryDTO;
import com.pms.system.entity.SysUser;
import com.pms.system.service.impl.SysRoleServiceImpl;
import com.pms.system.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/role")
@Tag(name = "角色管理")
public class SysRoleController {

    @Autowired
    private SysRoleServiceImpl roleService;

    @GetMapping("/page")
    @Operation(summary = "分页查询角色")
    public Result<PageResult<RoleVO>> page(RoleQueryDTO dto) {
        if (dto == null) {
            dto = new RoleQueryDTO();
        }
        Page<RoleVO> page = roleService.queryPage(dto);
        PageResult<RoleVO> result = new PageResult<>();
        result.setList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public Result<RoleVO> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        RoleVO vo = roleService.getById(id);
        return vo != null ? Result.success(vo) : Result.fail("角色不存在");
    }

    @PostMapping
    @Operation(summary = "新增角色")
    public Result<Void> add(@Valid @RequestBody RoleCreateDTO dto) {
        if (dto == null) {
            return Result.fail("参数不能为空");
        }
        roleService.createRole(dto);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改角色")
    public Result<Void> update(@Valid @RequestBody RoleCreateDTO dto) {
        if (dto == null) {
            return Result.fail("参数不能为空");
        }
        roleService.updateRole(dto);
        return Result.success();
    }

    @GetMapping("/assignedUsers/{roleId}")
    @Operation(summary = "获取已分配用户")
    public Result<List<SysUser>> getAssignedUsers(@PathVariable Long roleId) {
        if (roleId == null) {
            return Result.fail("角色ID不能为空");
        }
        List<SysUser> users = roleService.getAssignedUsers(roleId);
        return Result.success(users);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        roleService.removeById(id);
        return Result.success();
    }
}