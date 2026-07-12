package com.pms.system.controller;

import com.pms.common.model.Result;
import com.pms.system.entity.SysDictType;
import com.pms.system.service.impl.SysDictTypeServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/dict/type")
@Tag(name = "字典类型管理")
public class SysDictTypeController {

    @Autowired
    private SysDictTypeServiceImpl dictTypeService;

    @GetMapping("/list")
    @Operation(summary = "获取字典类型列表")
    public Result<List<SysDictType>> list() {
        List<SysDictType> list = dictTypeService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取字典类型详情")
    public Result<SysDictType> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysDictType dictType = dictTypeService.getById(id);
        return dictType != null ? Result.success(dictType) : Result.fail("字典类型不存在");
    }

    @PostMapping
    @Operation(summary = "新增字典类型")
    public Result<Void> add(@RequestBody SysDictType dictType) {
        if (dictType == null) {
            return Result.fail("参数不能为空");
        }
        dictTypeService.createDictType(dictType);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改字典类型")
    public Result<Void> update(@RequestBody SysDictType dictType) {
        if (dictType == null || dictType.getId() == null) {
            return Result.fail("参数不能为空");
        }
        dictTypeService.updateDictType(dictType);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除字典类型")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        dictTypeService.removeById(id);
        return Result.success();
    }
}