package com.pms.knowledge.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.knowledge.dto.StandardPartDTO;
import com.pms.knowledge.entity.StandardPart;
import com.pms.knowledge.service.StandardPartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/knowledge/standard-part")
public class StandardPartController {

    @Autowired
    private StandardPartService standardPartService;

    @GetMapping("/page")
    public Page<StandardPart> page(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size,
                                   @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<StandardPart> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(StandardPart::getPartNo, keyword).or().like(StandardPart::getPartName, keyword);
        }
        wrapper.orderByDesc(StandardPart::getCreateTime);
        return standardPartService.page(new Page<>(page, size), wrapper);
    }

    @GetMapping("/{id}")
    public StandardPart detail(@PathVariable Long id) {
        return standardPartService.getById(id);
    }

    @PostMapping
    public void create(@RequestBody StandardPartDTO dto) {
        standardPartService.create(dto);
    }

    @PutMapping
    public void update(@RequestBody StandardPartDTO dto) {
        standardPartService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        standardPartService.delete(id);
    }
}
