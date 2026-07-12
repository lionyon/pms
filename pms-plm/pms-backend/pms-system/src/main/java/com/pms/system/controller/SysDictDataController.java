package com.pms.system.controller;

import com.pms.common.model.Result;
import com.pms.system.entity.SysDictData;
import com.pms.system.service.impl.SysDictDataServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/dict/data")
@Tag(name = "字典数据管理")
public class SysDictDataController {

    @Autowired
    private SysDictDataServiceImpl dictDataService;

    @GetMapping("/type/{dictType}")
    @Operation(summary = "根据字典类型获取字典数据")
    public Result<List<SysDictData>> getByType(@PathVariable String dictType) {
        if (dictType == null || dictType.isEmpty()) {
            return Result.fail("字典类型不能为空");
        }
        List<SysDictData> data = dictDataService.getByDictType(dictType);
        return Result.success(data);
    }

    @GetMapping("/list")
    @Operation(summary = "获取字典数据列表")
    public Result<List<SysDictData>> list() {
        List<SysDictData> list = dictDataService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取字典数据详情")
    public Result<SysDictData> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysDictData data = dictDataService.getById(id);
        return data != null ? Result.success(data) : Result.fail("字典数据不存在");
    }

    @PostMapping
    @Operation(summary = "新增字典数据")
    public Result<Void> add(@RequestBody SysDictData dictData) {
        if (dictData == null) {
            return Result.fail("参数不能为空");
        }
        dictDataService.createDictData(dictData);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改字典数据")
    public Result<Void> update(@RequestBody SysDictData dictData) {
        if (dictData == null || dictData.getId() == null) {
            return Result.fail("参数不能为空");
        }
        dictDataService.updateDictData(dictData);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除字典数据")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        dictDataService.removeById(id);
        return Result.success();
    }
}