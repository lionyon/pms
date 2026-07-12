package com.pms.knowledge.controller;

import com.pms.knowledge.entity.KnowledgeCategory;
import com.pms.knowledge.service.KnowledgeCategoryService;
import com.pms.knowledge.vo.CategoryTreeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/knowledge/category")
public class KnowledgeCategoryController {

    @Autowired
    private KnowledgeCategoryService categoryService;

    @GetMapping("/tree")
    public List<CategoryTreeVO> tree() {
        return categoryService.tree();
    }

    @GetMapping("/list")
    public List<KnowledgeCategory> list(@RequestParam(required = false) Long parentId) {
        return categoryService.listByParentId(parentId);
    }

    @GetMapping("/{id}")
    public KnowledgeCategory detail(@PathVariable Long id) {
        return categoryService.getById(id);
    }

    @PostMapping
    public void create(@RequestBody KnowledgeCategory category) {
        categoryService.save(category);
    }

    @PutMapping
    public void update(@RequestBody KnowledgeCategory category) {
        categoryService.updateById(category);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.removeById(id);
    }
}
