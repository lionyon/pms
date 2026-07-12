package com.pms.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.project.dto.*;
import com.pms.project.entity.Task;
import com.pms.project.vo.GanttVO;
import com.pms.project.vo.TaskVO;
import com.pms.project.vo.WbsTreeVO;

import java.util.List;

public interface TaskService extends IService<Task> {
    TaskVO create(TaskCreateDTO dto);
    TaskVO update(TaskUpdateDTO dto);
    void delete(Long id);
    TaskVO getById(Long id);
    List<TaskVO> list(TaskQueryDTO dto);
    WbsTreeVO buildWbsTree(Long projectId);
    void assign(TaskAssignDTO dto);
    void updateProgress(TaskProgressDTO dto);
    void updateStatus(Long taskId, String status);
    void addAttachment(Long taskId, String fileName, String filePath, Long fileSize, String fileType);
    void addComment(Long taskId, String content, Long userId, String userName);
    List<GanttVO> getGantt(Long projectId);
    List<TaskVO> getMyTasks(Long userId);
    List<TaskVO> getDepartmentTasks(String department);
    void updateSortOrder(List<Long> taskIds);
}