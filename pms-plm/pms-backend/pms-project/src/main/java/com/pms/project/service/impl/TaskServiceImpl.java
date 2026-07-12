package com.pms.project.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.project.dto.*;
import com.pms.project.entity.*;
import com.pms.project.mapper.*;
import com.pms.project.service.ProjectService;
import com.pms.project.service.TaskService;
import com.pms.project.vo.GanttVO;
import com.pms.project.vo.TaskVO;
import com.pms.project.vo.WbsTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final TaskAttachmentMapper taskAttachmentMapper;
    private final TaskCommentMapper taskCommentMapper;
    private final TaskLogMapper taskLogMapper;
    private final ProjectService projectService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO create(TaskCreateDTO dto) {
        Task task = BeanUtil.copyProperties(dto, Task.class);
        task.setTaskCode(generateCode());
        if (StrUtil.isBlank(task.getStatus())) {
            task.setStatus("PENDING");
        }
        task.setProgress(0.0);
        if (task.getParentId() != null) {
            Task parent = getById(task.getParentId());
            if (parent == null) {
                throw new BusinessException("父任务不存在");
            }
            task.setLevel(parent.getLevel() != null ? parent.getLevel() + 1 : 1);
        } else {
            task.setLevel(1);
        }
        save(task);
        addLog(task.getId(), "CREATE", "task", null, task.getTaskName(), "创建任务");
        projectService.updateProgress(task.getProjectId());
        log.info("Created task: {}", task.getTaskCode());
        return toVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO update(TaskUpdateDTO dto) {
        Task task = getById(dto.getId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        String oldStatus = task.getStatus();
        BeanUtil.copyProperties(dto, task, "id", "taskCode", "projectId", "createTime", "createBy", "deleted", "level", "path");
        updateById(task);
        if (!Objects.equals(oldStatus, task.getStatus())) {
            addLog(task.getId(), "STATUS_CHANGE", "status", oldStatus, task.getStatus(), "状态变更");
        }
        projectService.updateProgress(task.getProjectId());
        log.info("Updated task: {}", task.getTaskCode());
        return toVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Task task = getById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        List<Task> children = list(new LambdaQueryWrapper<Task>().eq(Task::getParentId, id));
        if (CollUtil.isNotEmpty(children)) {
            throw new BusinessException("存在子任务，无法删除");
        }
        removeById(id);
        taskAttachmentMapper.delete(new LambdaQueryWrapper<TaskAttachment>().eq(TaskAttachment::getTaskId, id));
        taskCommentMapper.delete(new LambdaQueryWrapper<TaskComment>().eq(TaskComment::getTaskId, id));
        log.info("Deleted task: {}", id);
    }

    @Override
    public TaskVO getById(Long id) {
        Task task = super.getById(id);
        return task == null ? null : toVO(task);
    }

    @Override
    public List<TaskVO> list(TaskQueryDTO dto) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(dto.getProjectId() != null, Task::getProjectId, dto.getProjectId())
                .eq(dto.getParentId() != null, Task::getParentId, dto.getParentId())
                .like(StrUtil.isNotBlank(dto.getTaskName()), Task::getTaskName, dto.getTaskName())
                .eq(StrUtil.isNotBlank(dto.getTaskType()), Task::getTaskType, dto.getTaskType())
                .eq(StrUtil.isNotBlank(dto.getStatus()), Task::getStatus, dto.getStatus())
                .eq(dto.getPriority() != null, Task::getPriority, dto.getPriority())
                .eq(dto.getAssigneeId() != null, Task::getAssigneeId, dto.getAssigneeId())
                .eq(StrUtil.isNotBlank(dto.getDepartment()), Task::getDepartment, dto.getDepartment())
                .ge(dto.getStartDateBegin() != null, Task::getStartDate, dto.getStartDateBegin())
                .le(dto.getStartDateEnd() != null, Task::getStartDate, dto.getStartDateEnd())
                .orderByAsc(Task::getSortOrder).orderByAsc(Task::getLevel);
        Page<Task> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public WbsTreeVO buildWbsTree(Long projectId) {
        List<Task> allTasks = list(new LambdaQueryWrapper<Task>().eq(Task::getProjectId, projectId).orderByAsc(Task::getSortOrder));
        WbsTreeVO tree = new WbsTreeVO();
        tree.setProjectId(projectId);
        tree.setNodes(buildTree(allTasks, null));
        return tree;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(TaskAssignDTO dto) {
        Task task = getById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        String oldAssignee = task.getAssigneeName();
        task.setAssigneeId(dto.getAssigneeId());
        task.setAssigneeName(dto.getAssigneeName());
        task.setDepartment(dto.getDepartment());
        updateById(task);
        addLog(task.getId(), "ASSIGN", "assignee", oldAssignee, dto.getAssigneeName(), "分配任务");
        log.info("Assigned task {} to {}", task.getTaskCode(), dto.getAssigneeName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(TaskProgressDTO dto) {
        Task task = getById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        double oldProgress = task.getProgress() != null ? task.getProgress() : 0.0;
        task.setProgress(dto.getProgress());
        if (dto.getProgress() >= 100.0) {
            task.setStatus("COMPLETED");
        } else if (dto.getProgress() > 0) {
            task.setStatus("IN_PROGRESS");
        }
        updateById(task);
        addLog(task.getId(), "PROGRESS", "progress", String.valueOf(oldProgress), String.valueOf(dto.getProgress()), dto.getRemark());
        projectService.updateProgress(task.getProjectId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long taskId, String status) {
        Task task = getById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        String oldStatus = task.getStatus();
        task.setStatus(status);
        if ("COMPLETED".equals(status)) {
            task.setProgress(100.0);
            task.setActualEndDate(LocalDate.now());
        } else if ("IN_PROGRESS".equals(status) && task.getActualStartDate() == null) {
            task.setActualStartDate(LocalDate.now());
        }
        updateById(task);
        addLog(taskId, "STATUS_CHANGE", "status", oldStatus, status, "状态变更");
        projectService.updateProgress(task.getProjectId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAttachment(Long taskId, String fileName, String filePath, Long fileSize, String fileType) {
        TaskAttachment attachment = new TaskAttachment();
        attachment.setTaskId(taskId);
        attachment.setFileName(fileName);
        attachment.setFilePath(filePath);
        attachment.setFileSize(fileSize);
        attachment.setFileType(fileType);
        taskAttachmentMapper.insert(attachment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Long taskId, String content, Long userId, String userName) {
        TaskComment comment = new TaskComment();
        comment.setTaskId(taskId);
        comment.setContent(content);
        comment.setUserId(userId);
        comment.setUserName(userName);
        taskCommentMapper.insert(comment);
    }

    @Override
    public List<GanttVO> getGantt(Long projectId) {
        List<Task> tasks = list(new LambdaQueryWrapper<Task>()
                .eq(Task::getProjectId, projectId)
                .orderByAsc(Task::getSortOrder));
        return tasks.stream().map(task -> {
            GanttVO vo = new GanttVO();
            vo.setTaskId(task.getId());
            vo.setTaskName(task.getTaskName());
            vo.setParentId(task.getParentId());
            vo.setAssigneeName(task.getAssigneeName());
            vo.setStatus(task.getStatus());
            vo.setProgress(task.getProgress());
            vo.setStartDate(task.getStartDate());
            vo.setEndDate(task.getEndDate());
            if (task.getStartDate() != null && task.getEndDate() != null) {
                vo.setDuration((int) ChronoUnit.DAYS.between(task.getStartDate(), task.getEndDate()));
            }
            vo.setLevel(task.getLevel());
            vo.setSortOrder(task.getSortOrder());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<TaskVO> getMyTasks(Long userId) {
        return list(new LambdaQueryWrapper<Task>().eq(Task::getAssigneeId, userId).orderByDesc(Task::getCreateTime))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<TaskVO> getDepartmentTasks(String department) {
        return list(new LambdaQueryWrapper<Task>().eq(Task::getDepartment, department).orderByDesc(Task::getCreateTime))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSortOrder(List<Long> taskIds) {
        if (CollUtil.isEmpty(taskIds)) {
            return;
        }
        for (int i = 0; i < taskIds.size(); i++) {
            Task task = getById(taskIds.get(i));
            if (task != null) {
                task.setSortOrder(i + 1);
                updateById(task);
            }
        }
        log.info("Updated sort order for {} tasks", taskIds.size());
    }

    // ========== Helper Methods ==========

    private List<WbsTreeVO.WbsTreeNodeVO> buildTree(List<Task> tasks, Long parentId) {
        List<WbsTreeVO.WbsTreeNodeVO> nodes = new ArrayList<>();
        for (Task task : tasks) {
            if (Objects.equals(task.getParentId(), parentId)) {
                WbsTreeVO.WbsTreeNodeVO node = new WbsTreeVO.WbsTreeNodeVO();
                node.setId(task.getId());
                node.setParentId(task.getParentId());
                node.setName(task.getTaskName());
                node.setType(task.getTaskType());
                node.setStatus(task.getStatus());
                node.setProgress(task.getProgress());
                node.setAssigneeName(task.getAssigneeName());
                node.setSortOrder(task.getSortOrder());
                node.setChildren(buildTree(tasks, task.getId()));
                nodes.add(node);
            }
        }
        return nodes;
    }

    private void addLog(Long taskId, String action, String field, String oldValue, String newValue, String remark) {
        TaskLog logEntry = new TaskLog();
        logEntry.setTaskId(taskId);
        logEntry.setAction(action);
        logEntry.setField(field);
        logEntry.setOldValue(oldValue);
        logEntry.setNewValue(newValue);
        logEntry.setRemark(remark);
        taskLogMapper.insert(logEntry);
    }

    private TaskVO toVO(Task task) {
        TaskVO vo = BeanUtil.copyProperties(task, TaskVO.class);
        List<Task> children = list(new LambdaQueryWrapper<Task>().eq(Task::getParentId, task.getId()).orderByAsc(Task::getSortOrder));
        if (CollUtil.isNotEmpty(children)) {
            vo.setChildren(children.stream().map(this::toVO).collect(Collectors.toList()));
        }
        List<TaskAttachment> attachments = taskAttachmentMapper.selectList(
                new LambdaQueryWrapper<TaskAttachment>().eq(TaskAttachment::getTaskId, task.getId()));
        if (CollUtil.isNotEmpty(attachments)) {
            vo.setAttachments(attachments.stream().map(a -> {
                TaskVO.TaskAttachmentVO ta = new TaskVO.TaskAttachmentVO();
                ta.setId(a.getId());
                ta.setFileName(a.getFileName());
                ta.setFilePath(a.getFilePath());
                ta.setFileSize(a.getFileSize());
                return ta;
            }).collect(Collectors.toList()));
        }
        List<TaskComment> comments = taskCommentMapper.selectList(
                new LambdaQueryWrapper<TaskComment>().eq(TaskComment::getTaskId, task.getId()).orderByDesc(TaskComment::getCreateTime));
        if (CollUtil.isNotEmpty(comments)) {
            vo.setComments(comments.stream().map(c -> {
                TaskVO.TaskCommentVO tc = new TaskVO.TaskCommentVO();
                tc.setId(c.getId());
                tc.setContent(c.getContent());
                tc.setUserId(c.getUserId());
                tc.setUserName(c.getUserName());
                tc.setReplyTo(c.getReplyTo());
                tc.setReplyToName(c.getReplyToName());
                tc.setCreateTime(c.getCreateTime());
                return tc;
            }).collect(Collectors.toList()));
        }
        return vo;
    }

    private synchronized String generateCode() {
        return "TK" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000));
    }
}