package com.pms.part.controller;

import com.pms.common.util.R;
import com.pms.part.dto.*;
import com.pms.part.service.PartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/part")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;

    @PostMapping
    public R<?> create(@Valid @RequestBody PartCreateDTO dto) {
        return R.ok(partService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody PartUpdateDTO dto) {
        return R.ok(partService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        partService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(partService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody PartQueryDTO dto) {
        return R.ok(partService.list(dto));
    }

    @GetMapping("/category/tree")
    public R<?> getCategoryTree() {
        return R.ok(partService.getCategoryTree());
    }

    @PostMapping("/category")
    public R<?> createCategory(@Valid @RequestBody PartCategoryDTO dto) {
        return R.ok(partService.createCategory(dto));
    }

    @PutMapping("/category")
    public R<?> updateCategory(@Valid @RequestBody PartCategoryDTO dto) {
        partService.updateCategory(dto);
        return R.ok();
    }

    @DeleteMapping("/category/{id}")
    public R<?> deleteCategory(@PathVariable Long id) {
        partService.deleteCategory(id);
        return R.ok();
    }

    @GetMapping("/where-used/{partId}")
    public R<?> findWhereUsed(@PathVariable Long partId) {
        return R.ok(partService.findWhereUsed(partId));
    }

    @PostMapping("/import")
    public R<?> importParts(@Valid @RequestBody PartCreateDTO dto) {
        partService.importParts(dto);
        return R.ok();
    }

    @PostMapping("/export")
    public void exportParts(@RequestBody PartQueryDTO dto, HttpServletResponse response) {
        partService.exportParts(dto, response);
    }
}