package com.pms.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import com.pms.system.entity.SysNotice;
import com.pms.system.service.impl.SysNoticeServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/system/notice")
@Tag(name = "通知公告管理")
public class SysNoticeController {

    @Autowired
    private SysNoticeServiceImpl noticeService;

    @GetMapping("/page")
    @Operation(summary = "分页查询通知公告")
    public Result<PageResult<SysNotice>> page(@RequestParam(defaultValue = "1") long pageNum,
                                               @RequestParam(defaultValue = "10") long pageSize) {
        Page<SysNotice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysNotice::getCreateTime);
        Page<SysNotice> result = noticeService.page(page, wrapper);
        PageResult<SysNotice> pageResult = new PageResult<>();
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取通知公告详情")
    public Result<SysNotice> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysNotice notice = noticeService.getById(id);
        return notice != null ? Result.success(notice) : Result.fail("通知公告不存在");
    }

    @PostMapping
    @Operation(summary = "新增通知公告")
    public Result<Void> add(@RequestBody SysNotice notice) {
        if (notice == null) {
            return Result.fail("参数不能为空");
        }
        noticeService.createNotice(notice);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改通知公告")
    public Result<Void> update(@RequestBody SysNotice notice) {
        if (notice == null || notice.getId() == null) {
            return Result.fail("参数不能为空");
        }
        noticeService.updateNotice(notice);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知公告")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        noticeService.removeById(id);
        return Result.success();
    }
}