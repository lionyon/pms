package com.pms.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.entity.SysNotification;
import com.pms.system.service.impl.SysNotificationServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/system/notification")
@Tag(name = "系统通知管理")
public class SysNotificationController {

    @Autowired
    private SysNotificationServiceImpl notificationService;

    @GetMapping("/page")
    @Operation(summary = "分页查询通知")
    public Result<PageResult<SysNotification>> page(@RequestParam(defaultValue = "1") long pageNum,
                                                     @RequestParam(defaultValue = "10") long pageSize,
                                                     @RequestParam(required = false) Long userId) {
        Page<SysNotification> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysNotification> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SysNotification::getUserId, userId);
        }
        wrapper.orderByDesc(SysNotification::getCreateTime);
        Page<SysNotification> result = notificationService.page(page, wrapper);
        PageResult<SysNotification> pageResult = new PageResult<>();
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取通知详情")
    public Result<SysNotification> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysNotification notification = notificationService.getById(id);
        return notification != null ? Result.success(notification) : Result.fail("通知不存在");
    }

    @PostMapping
    @Operation(summary = "新增通知")
    public Result<Void> add(@RequestBody SysNotification notification) {
        if (notification == null) {
            return Result.fail("参数不能为空");
        }
        notificationService.createNotification(notification);
        return Result.success();
    }

    @PutMapping("/read/{id}")
    @Operation(summary = "标记已读")
    public Result<Void> markAsRead(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        notificationService.markAsRead(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        notificationService.removeById(id);
        return Result.success();
    }
}