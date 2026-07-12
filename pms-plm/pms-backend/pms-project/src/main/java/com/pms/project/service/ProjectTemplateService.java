package com.pms.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.project.entity.ProjectTemplate;

import java.util.List;

public interface ProjectTemplateService extends IService<ProjectTemplate> {
    ProjectTemplate create(ProjectTemplate template);
    ProjectTemplate update(ProjectTemplate template);
    void delete(Long id);
    ProjectTemplate getById(Long id);
    List<ProjectTemplate> listAll();
    Long applyTemplate(Long templateId, Long projectId);
}