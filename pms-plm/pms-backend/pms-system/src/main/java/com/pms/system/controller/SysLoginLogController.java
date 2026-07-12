package com.pms.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.entity.SysLoginLog;
import com.pms.system.service.impl.SysLoginLogServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/system/loginLog")
@Tag(name = "登录日志管理")
public class SysLoginLogController {

    @Autowired
    private SysLoginLogServiceImpl loginLogService;

    @GetMapping("/page")
    @Operation(summary = "分页查询登录日志")
    public Result<PageResult<SysLoginLog>> page(@RequestParam(defaultValue = "1") long pageNum,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysLoginLog::getCreateTime);
        Page<SysLoginLog> result = loginLogService.page(page, wrapper);
        PageResult<SysLoginLog> pageResult = new PageResult<>();
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);
        return Result.success(pageResult);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除登录日志")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        loginLogService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/clean")
    @Operation(summary = "清空登录日志")
    public Result<Void> clean() {
        loginLogService.remove(new LambdaQueryWrapper<>());
        return Result.success();
    }
}