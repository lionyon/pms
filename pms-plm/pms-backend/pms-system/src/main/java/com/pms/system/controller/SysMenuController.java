package com.pms.system.controller;

import com.pms.common.model.Result;
import com.pms.system.entity.SysMenu;
import com.pms.system.service.impl.SysMenuServiceImpl;
import com.pms.system.vo.MenuVO;
import com.pms.system.vo.RouterVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/system/menu")
@Tag(name = "菜单管理")
public class SysMenuController {

    @Autowired
    private SysMenuServiceImpl menuService;

    @GetMapping("/tree")
    @Operation(summary = "获取菜单树")
    public Result<List<MenuVO>> tree() {
        List<MenuVO> tree = menuService.getMenuTree();
        return Result.success(tree);
    }

    @GetMapping("/routers")
    @Operation(summary = "获取路由")
    public Result<List<RouterVO>> routers(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        List<RouterVO> routers = menuService.getRouters(userId);
        return Result.success(routers);
    }

    @GetMapping("/list")
    @Operation(summary = "获取菜单列表")
    public Result<List<SysMenu>> list() {
        List<SysMenu> list = menuService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取菜单详情")
    public Result<SysMenu> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        SysMenu menu = menuService.getById(id);
        return menu != null ? Result.success(menu) : Result.fail("菜单不存在");
    }

    @PostMapping
    @Operation(summary = "新增菜单")
    public Result<Void> add(@RequestBody SysMenu menu) {
        if (menu == null) {
            return Result.fail("参数不能为空");
        }
        menuService.createMenu(menu);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改菜单")
    public Result<Void> update(@RequestBody SysMenu menu) {
        if (menu == null || menu.getId() == null) {
            return Result.fail("参数不能为空");
        }
        menuService.updateMenu(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        menuService.removeById(id);
        return Result.success();
    }
}