package com.pms.system.controller;

import com.pms.common.model.Result;
import com.pms.system.entity.SysConfig;
import com.pms.system.service.impl.SysConfigServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/config")
@Tag(name = "参数配置管理")
public class SysConfigController {

    @Autowired
    private SysConfigServiceImpl configService;

    @GetMapping("/value/{configKey}")
    @Operation(summary = "根据Key获取配置值")
    public Result<String> getValue(@PathVariable String configKey) {
        if (configKey == null || configKey.isEmpty()) {
            return Result.fail("配置Key不能为空");
        }
        String value = configService.getConfigValueByKey(configKey);
        return Result.success(value);
    }

    @GetMapping("/list")
    @Operation(summary = "获取配置列表")
    public Result<List<SysConfig>> list() {
        List<SysConfig> list = configService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取配置详情")
    public Result<SysConfig> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysConfig config = configService.getById(id);
        return config != null ? Result.success(config) : Result.fail("配置不存在");
    }

    @PostMapping
    @Operation(summary = "新增配置")
    public Result<Void> add(@RequestBody SysConfig config) {
        if (config == null) {
            return Result.fail("参数不能为空");
        }
        configService.createConfig(config);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改配置")
    public Result<Void> update(@RequestBody SysConfig config) {
        if (config == null || config.getId() == null) {
            return Result.fail("参数不能为空");
        }
        configService.updateConfig(config);
        return Result.success();
    }

    @PostMapping("/refreshCache")
    @Operation(summary = "刷新配置缓存")
    public Result<Void> refreshCache() {
        configService.refreshCache();
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        configService.removeById(id);
        return Result.success();
    }
}