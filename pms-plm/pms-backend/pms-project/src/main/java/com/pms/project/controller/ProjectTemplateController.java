package com.pms.project.controller;

import com.pms.common.util.R;
import com.pms.project.entity.ProjectTemplate;
import com.pms.project.service.ProjectTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/project-template")
@RequiredArgsConstructor
public class ProjectTemplateController {

    private final ProjectTemplateService projectTemplateService;

    @PostMapping
    public R<?> create(@RequestBody ProjectTemplate template) {
        return R.ok(projectTemplateService.create(template));
    }

    @PutMapping
    public R<?> update(@RequestBody ProjectTemplate template) {
        return R.ok(projectTemplateService.update(template));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        projectTemplateService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(projectTemplateService.getById(id));
    }

    @GetMapping("/all")
    public R<?> listAll() {
        return R.ok(projectTemplateService.listAll());
    }

    @PostMapping("/apply")
    public R<?> applyTemplate(@RequestParam Long templateId, @RequestParam Long projectId) {
        return R.ok(projectTemplateService.applyTemplate(templateId, projectId));
    }
}