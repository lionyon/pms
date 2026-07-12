package com.pms.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.project.dto.ProjectCreateDTO;
import com.pms.project.dto.ProjectQueryDTO;
import com.pms.project.dto.ProjectUpdateDTO;
import com.pms.project.entity.Project;
import com.pms.project.vo.ProjectStatVO;
import com.pms.project.vo.ProjectVO;

import java.util.List;

public interface ProjectService extends IService<Project> {
    ProjectVO create(ProjectCreateDTO dto);
    ProjectVO update(ProjectUpdateDTO dto);
    void delete(Long id);
    ProjectVO getById(Long id);
    List<ProjectVO> list(ProjectQueryDTO dto);
    void addProduct(Long projectId, Long productId, String productName, String productCode);
    void removeProduct(Long projectId, Long productId);
    void addMember(Long projectId, Long userId, String userName, String role);
    void removeMember(Long projectId, Long userId);
    void generateMilestones(Long projectId);
    ProjectVO createFromTemplate(ProjectCreateDTO dto);
    ProjectStatVO getStat(Long projectId);
    void updateProgress(Long projectId);
}