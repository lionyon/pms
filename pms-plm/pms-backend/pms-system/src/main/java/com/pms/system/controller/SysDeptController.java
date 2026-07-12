package com.pms.system.controller;

import com.pms.common.model.Result;
import com.pms.system.entity.SysDept;
import com.pms.system.service.impl.SysDeptServiceImpl;
import com.pms.system.vo.DeptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/dept")
@Tag(name = "部门管理")
public class SysDeptController {

    @Autowired
    private SysDeptServiceImpl deptService;

    @GetMapping("/tree")
    @Operation(summary = "获取部门树")
    public Result<List<DeptVO>> tree() {
        List<DeptVO> tree = deptService.getDeptTree();
        return Result.success(tree);
    }

    @GetMapping("/list")
    @Operation(summary = "获取部门列表")
    public Result<List<SysDept>> list() {
        List<SysDept> list = deptService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取部门详情")
    public Result<SysDept> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysDept dept = deptService.getById(id);
        return dept != null ? Result.success(dept) : Result.fail("部门不存在");
    }

    @PostMapping
    @Operation(summary = "新增部门")
    public Result<Void> add(@RequestBody SysDept dept) {
        if (dept == null) {
            return Result.fail("参数不能为空");
        }
        deptService.createDept(dept);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改部门")
    public Result<Void> update(@RequestBody SysDept dept) {
        if (dept == null || dept.getId() == null) {
            return Result.fail("参数不能为空");
        }
        deptService.updateDept(dept);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除部门")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        deptService.removeById(id);
        return Result.success();
    }
}