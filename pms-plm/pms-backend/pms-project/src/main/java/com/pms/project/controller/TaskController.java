package com.pms.project.controller;

import com.pms.common.util.R;
import com.pms.project.dto.*;
import com.pms.project.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public R<?> create(@Valid @RequestBody TaskCreateDTO dto) {
        return R.ok(taskService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody TaskUpdateDTO dto) {
        return R.ok(taskService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        taskService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(taskService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody TaskQueryDTO dto) {
        return R.ok(taskService.list(dto));
    }

    @GetMapping("/wbs/{projectId}")
    public R<?> buildWbsTree(@PathVariable Long projectId) {
        return R.ok(taskService.buildWbsTree(projectId));
    }

    @PutMapping("/assign")
    public R<?> assign(@Valid @RequestBody TaskAssignDTO dto) {
        taskService.assign(dto);
        return R.ok();
    }

    @PutMapping("/progress")
    public R<?> updateProgress(@Valid @RequestBody TaskProgressDTO dto) {
        taskService.updateProgress(dto);
        return R.ok();
    }

    @PutMapping("/{taskId}/status/{status}")
    public R<?> updateStatus(@PathVariable Long taskId, @PathVariable String status) {
        taskService.updateStatus(taskId, status);
        return R.ok();
    }

    @PostMapping("/{taskId}/attachment")
    public R<?> addAttachment(@PathVariable Long taskId,
                              @RequestParam String fileName, @RequestParam String filePath,
                              @RequestParam Long fileSize, @RequestParam String fileType) {
        taskService.addAttachment(taskId, fileName, filePath, fileSize, fileType);
        return R.ok();
    }

    @PostMapping("/{taskId}/comment")
    public R<?> addComment(@PathVariable Long taskId,
                           @RequestParam String content,
                           @RequestParam Long userId,
                           @RequestParam String userName) {
        taskService.addComment(taskId, content, userId, userName);
        return R.ok();
    }

    @GetMapping("/gantt/{projectId}")
    public R<?> getGantt(@PathVariable Long projectId) {
        return R.ok(taskService.getGantt(projectId));
    }

    @GetMapping("/my/{userId}")
    public R<?> getMyTasks(@PathVariable Long userId) {
        return R.ok(taskService.getMyTasks(userId));
    }

    @GetMapping("/department/{department}")
    public R<?> getDepartmentTasks(@PathVariable String department) {
        return R.ok(taskService.getDepartmentTasks(department));
    }

    @PutMapping("/sort")
    public R<?> updateSortOrder(@RequestBody List<Long> taskIds) {
        taskService.updateSortOrder(taskIds);
        return R.ok();
    }
}