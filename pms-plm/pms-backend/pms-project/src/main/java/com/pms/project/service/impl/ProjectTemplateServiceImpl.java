package com.pms.project.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.project.entity.ProjectTemplate;
import com.pms.project.entity.TemplateTask;
import com.pms.project.mapper.ProjectTemplateMapper;
import com.pms.project.mapper.TemplateTaskMapper;
import com.pms.project.service.ProjectTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectTemplateServiceImpl extends ServiceImpl<ProjectTemplateMapper, ProjectTemplate> implements ProjectTemplateService {

    private final TemplateTaskMapper templateTaskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectTemplate create(ProjectTemplate template) {
        save(template);
        log.info("Created template: {}", template.getTemplateName());
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectTemplate update(ProjectTemplate template) {
        if (getById(template.getId()) == null) {
            throw new BusinessException("模板不存在");
        }
        updateById(template);
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("模板不存在");
        }
        removeById(id);
        templateTaskMapper.delete(new LambdaQueryWrapper<TemplateTask>().eq(TemplateTask::getTemplateId, id));
        log.info("Deleted template: {}", id);
    }

    @Override
    public ProjectTemplate getById(Long id) {
        return super.getById(id);
    }

    @Override
    public List<ProjectTemplate> listAll() {
        return list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyTemplate(Long templateId, Long projectId) {
        List<TemplateTask> templateTasks = templateTaskMapper.selectList(
                new LambdaQueryWrapper<TemplateTask>().eq(TemplateTask::getTemplateId, templateId).orderByAsc(TemplateTask::getSortOrder));
        if (CollUtil.isEmpty(templateTasks)) {
            throw new BusinessException("模板中没有任务");
        }
        log.info("Applied template {} to project {}, {} tasks", templateId, projectId, templateTasks.size());
        return (long) templateTasks.size();
    }
}