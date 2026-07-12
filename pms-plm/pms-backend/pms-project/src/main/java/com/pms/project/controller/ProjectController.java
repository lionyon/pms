package com.pms.project.controller;

import com.pms.common.util.R;
import com.pms.project.dto.ProjectCreateDTO;
import com.pms.project.dto.ProjectQueryDTO;
import com.pms.project.dto.ProjectUpdateDTO;
import com.pms.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public R<?> create(@Valid @RequestBody ProjectCreateDTO dto) {
        return R.ok(projectService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody ProjectUpdateDTO dto) {
        return R.ok(projectService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        projectService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(projectService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody ProjectQueryDTO dto) {
        return R.ok(projectService.list(dto));
    }

    @PostMapping("/product")
    public R<?> addProduct(@RequestParam Long projectId, @RequestParam Long productId,
                           @RequestParam(required = false) String productName,
                           @RequestParam(required = false) String productCode) {
        projectService.addProduct(projectId, productId, productName, productCode);
        return R.ok();
    }

    @DeleteMapping("/product")
    public R<?> removeProduct(@RequestParam Long projectId, @RequestParam Long productId) {
        projectService.removeProduct(projectId, productId);
        return R.ok();
    }

    @PostMapping("/member")
    public R<?> addMember(@RequestParam Long projectId, @RequestParam Long userId,
                          @RequestParam String userName, @RequestParam String role) {
        projectService.addMember(projectId, userId, userName, role);
        return R.ok();
    }

    @DeleteMapping("/member")
    public R<?> removeMember(@RequestParam Long projectId, @RequestParam Long userId) {
        projectService.removeMember(projectId, userId);
        return R.ok();
    }

    @PostMapping("/{id}/milestones")
    public R<?> generateMilestones(@PathVariable Long id) {
        projectService.generateMilestones(id);
        return R.ok();
    }

    @PostMapping("/from-template")
    public R<?> createFromTemplate(@Valid @RequestBody ProjectCreateDTO dto) {
        return R.ok(projectService.createFromTemplate(dto));
    }

    @GetMapping("/{id}/stat")
    public R<?> getStat(@PathVariable Long id) {
        return R.ok(projectService.getStat(id));
    }

    @PutMapping("/{id}/progress")
    public R<?> updateProgress(@PathVariable Long id) {
        projectService.updateProgress(id);
        return R.ok();
    }
}