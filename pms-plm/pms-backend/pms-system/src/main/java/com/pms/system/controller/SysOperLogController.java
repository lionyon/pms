package com.pms.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.entity.SysOperLog;
import com.pms.system.service.impl.SysOperLogServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/system/operLog")
@Tag(name = "操作日志管理")
public class SysOperLogController {

    @Autowired
    private SysOperLogServiceImpl operLogService;

    @GetMapping("/page")
    @Operation(summary = "分页查询操作日志")
    public Result<PageResult<SysOperLog>> page(@RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        Page<SysOperLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysOperLog::getCreateTime);
        Page<SysOperLog> result = operLogService.page(page, wrapper);
        PageResult<SysOperLog> pageResult = new PageResult<>();
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);
        return Result.success(pageResult);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除操作日志")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        operLogService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/clean")
    @Operation(summary = "清空操作日志")
    public Result<Void> clean() {
        operLogService.remove(new LambdaQueryWrapper<>());
        return Result.success();
    }
}