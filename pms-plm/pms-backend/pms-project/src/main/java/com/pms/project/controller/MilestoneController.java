package com.pms.project.controller;

import com.pms.common.util.R;
import com.pms.project.dto.MilestoneDTO;
import com.pms.project.service.MilestoneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/milestone")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;

    @PostMapping
    public R<?> create(@RequestBody MilestoneDTO dto) {
        return R.ok(milestoneService.create(dto));
    }

    @PutMapping
    public R<?> update(@RequestBody MilestoneDTO dto) {
        return R.ok(milestoneService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        milestoneService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(milestoneService.getById(id));
    }

    @GetMapping("/project/{projectId}")
    public R<?> listByProject(@PathVariable Long projectId) {
        return R.ok(milestoneService.listByProject(projectId));
    }

    @PostMapping("/batch-init/{projectId}")
    public R<?> batchInit(@PathVariable Long projectId) {
        milestoneService.batchInit(projectId);
        return R.ok();
    }

    @PutMapping("/{id}/status/{status}")
    public R<?> updateStatus(@PathVariable Long id, @PathVariable String status) {
        milestoneService.updateStatus(id, status);
        return R.ok();
    }

    @GetMapping("/stat/{projectId}")
    public R<?> getStat(@PathVariable Long projectId) {
        return R.ok(milestoneService.getStat(projectId));
    }
}