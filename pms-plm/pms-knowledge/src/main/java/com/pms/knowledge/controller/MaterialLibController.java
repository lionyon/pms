package com.pms.knowledge.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.knowledge.dto.MaterialDTO;
import com.pms.knowledge.entity.MaterialLib;
import com.pms.knowledge.service.MaterialLibService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/knowledge/material")
public class MaterialLibController {

    @Autowired
    private MaterialLibService materialLibService;

    @GetMapping("/page")
    public Page<MaterialLib> page(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<MaterialLib> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(MaterialLib::getMaterialNo, keyword).or().like(MaterialLib::getMaterialName, keyword);
        }
        wrapper.orderByDesc(MaterialLib::getCreateTime);
        return materialLibService.page(new Page<>(page, size), wrapper);
    }

    @GetMapping("/{id}")
    public MaterialLib detail(@PathVariable Long id) {
        return materialLibService.getById(id);
    }

    @PostMapping
    public void create(@RequestBody MaterialDTO dto) {
        materialLibService.create(dto);
    }

    @PutMapping
    public void update(@RequestBody MaterialDTO dto) {
        materialLibService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        materialLibService.delete(id);
    }
}
