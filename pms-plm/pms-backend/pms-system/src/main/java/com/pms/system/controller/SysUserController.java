package com.pms.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.dto.ChangePasswordDTO;
import com.pms.system.dto.UserCreateDTO;
import com.pms.system.dto.UserQueryDTO;
import com.pms.system.dto.UserUpdateDTO;
import com.pms.system.service.impl.SysUserServiceImpl;
import com.pms.system.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/system/user")
@Tag(name = "用户管理")
public class SysUserController {

    @Autowired
    private SysUserServiceImpl userService;

    @GetMapping("/page")
    @Operation(summary = "分页查询用户")
    public Result<PageResult<UserVO>> page(UserQueryDTO dto) {
        if (dto == null) {
            dto = new UserQueryDTO();
        }
        Page<UserVO> page = userService.queryPage(dto);
        PageResult<UserVO> result = new PageResult<>();
        result.setList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<UserVO> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        UserVO vo = userService.getById(id);
        return vo != null ? Result.success(vo) : Result.fail("用户不存在");
    }

    @PostMapping
    @Operation(summary = "新增用户")
    public Result<Void> add(@Valid @RequestBody UserCreateDTO dto) {
        if (dto == null) {
            return Result.fail("参数不能为空");
        }
        userService.createUser(dto);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改用户")
    public Result<Void> update(@Valid @RequestBody UserUpdateDTO dto) {
        if (dto == null) {
            return Result.fail("参数不能为空");
        }
        userService.updateUser(dto);
        return Result.success();
    }

    @PutMapping("/resetPassword/{id}")
    @Operation(summary = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        userService.resetPassword(id);
        return Result.success();
    }

    @PutMapping("/changePassword")
    @Operation(summary = "修改密码")
    public Result<Void> changePassword(@RequestParam Long userId, @Valid @RequestBody ChangePasswordDTO dto) {
        if (userId == null || dto == null) {
            return Result.fail("参数不能为空");
        }
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "修改用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (id == null || status == null) {
            return Result.fail("参数不能为空");
        }
        userService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        userService.removeById(id);
        return Result.success();
    }
}