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
import com.pms.project.service.MilestoneService;
import com.pms.project.service.ProjectService;
import com.pms.project.vo.ProjectStatVO;
import com.pms.project.vo.ProjectVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private final ProjectProductMapper projectProductMapper;
    private final ProjectMemberMapper projectMemberMapper;
    private final TaskMapper taskMapper;
    private final MilestoneService milestoneService;
    private final ProjectTemplateMapper projectTemplateMapper;
    private final TemplateTaskMapper templateTaskMapper;

    private static final String[] MILESTONE_TYPES = {
            "项目立项", "需求确认", "方案设计", "样件开发",
            "测试验证", "试产", "量产批准", "项目结项"
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectVO create(ProjectCreateDTO dto) {
        Project project = BeanUtil.copyProperties(dto, Project.class);
        project.setProjectCode(generateCode());
        if (StrUtil.isBlank(project.getStatus())) {
            project.setStatus("NEW");
        }
        project.setProgress(0.0);
        save(project);

        if (CollUtil.isNotEmpty(dto.getProductIds())) {
            for (Long productId : dto.getProductIds()) {
                addProduct(project.getId(), productId, null, null);
            }
        }
        if (CollUtil.isNotEmpty(dto.getMembers())) {
            for (ProjectMemberDTO m : dto.getMembers()) {
                addMember(project.getId(), m.getUserId(), m.getUserName(), m.getRole());
            }
        }
        if (dto.getTemplateId() != null) {
            applyTemplate(project.getId(), dto.getTemplateId());
        }
        generateMilestones(project.getId());
        log.info("Created project: {}", project.getProjectCode());
        return toVO(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectVO update(ProjectUpdateDTO dto) {
        Project project = getById(dto.getId());
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        BeanUtil.copyProperties(dto, project, "id", "projectCode", "createTime", "createBy", "deleted");
        updateById(project);
        updateProgress(project.getId());
        log.info("Updated project: {}", project.getProjectCode());
        return toVO(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("项目不存在");
        }
        removeById(id);
        projectProductMapper.delete(new LambdaQueryWrapper<ProjectProduct>().eq(ProjectProduct::getProjectId, id));
        projectMemberMapper.delete(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getProjectId, id));
        log.info("Deleted project: {}", id);
    }

    @Override
    public ProjectVO getById(Long id) {
        Project project = super.getById(id);
        return project == null ? null : toVO(project);
    }

    @Override
    public List<ProjectVO> list(ProjectQueryDTO dto) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(dto.getProjectCode()), Project::getProjectCode, dto.getProjectCode())
                .like(StrUtil.isNotBlank(dto.getProjectName()), Project::getProjectName, dto.getProjectName())
                .eq(StrUtil.isNotBlank(dto.getProjectType()), Project::getProjectType, dto.getProjectType())
                .eq(StrUtil.isNotBlank(dto.getStatus()), Project::getStatus, dto.getStatus())
                .like(StrUtil.isNotBlank(dto.getCustomerName()), Project::getCustomerName, dto.getCustomerName())
                .eq(StrUtil.isNotBlank(dto.getDepartment()), Project::getDepartment, dto.getDepartment())
                .eq(dto.getManagerId() != null, Project::getManagerId, dto.getManagerId())
                .ge(dto.getStartDateBegin() != null, Project::getStartDate, dto.getStartDateBegin())
                .le(dto.getStartDateEnd() != null, Project::getStartDate, dto.getStartDateEnd())
                .orderByDesc(Project::getCreateTime);
        Page<Project> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProduct(Long projectId, Long productId, String productName, String productCode) {
        ProjectProduct pp = new ProjectProduct();
        pp.setProjectId(projectId);
        pp.setProductId(productId);
        pp.setProductName(productName);
        pp.setProductCode(productCode);
        projectProductMapper.insert(pp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeProduct(Long projectId, Long productId) {
        projectProductMapper.delete(new LambdaQueryWrapper<ProjectProduct>()
                .eq(ProjectProduct::getProjectId, projectId)
                .eq(ProjectProduct::getProductId, productId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMember(Long projectId, Long userId, String userName, String role) {
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setUserId(userId);
        member.setUserName(userName);
        member.setRole(role);
        projectMemberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long projectId, Long userId) {
        projectMemberMapper.delete(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateMilestones(Long projectId) {
        long count = milestoneService.count(new LambdaQueryWrapper<Milestone>().eq(Milestone::getProjectId, projectId));
        if (count > 0) {
            return;
        }
        Project project = getById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        LocalDate start = project.getStartDate() != null ? project.getStartDate() : LocalDate.now();
        LocalDate end = project.getEndDate() != null ? project.getEndDate() : start.plusMonths(6);
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(start, end);

        for (int i = 0; i < MILESTONE_TYPES.length; i++) {
            MilestoneDTO dto = new MilestoneDTO();
            dto.setProjectId(projectId);
            dto.setMilestoneName(MILESTONE_TYPES[i]);
            dto.setMilestoneType(MILESTONE_TYPES[i]);
            dto.setSeqNo(i + 1);
            dto.setPlannedDate(start.plusDays(totalDays * i / (MILESTONE_TYPES.length - 1)));
            dto.setStatus("PENDING");
            milestoneService.create(dto);
        }
        log.info("Generated {} milestones for project {}", MILESTONE_TYPES.length, projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectVO createFromTemplate(ProjectCreateDTO dto) {
        if (dto.getTemplateId() == null) {
            throw new BusinessException("模板ID不能为空");
        }
        ProjectVO vo = create(dto);
        applyTemplate(vo.getId(), dto.getTemplateId());
        return getById(vo.getId());
    }

    @Override
    public ProjectStatVO getStat(Long projectId) {
        Project project = getById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>().eq(Task::getProjectId, projectId));
        List<Milestone> milestones = milestoneService.list(new LambdaQueryWrapper<Milestone>().eq(Milestone::getProjectId, projectId));
        List<ProjectMember> members = projectMemberMapper.selectList(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getProjectId, projectId));

        ProjectStatVO stat = new ProjectStatVO();
        stat.setProjectId(projectId);
        stat.setProjectName(project.getProjectName());
        stat.setTotalTasks(tasks.size());
        stat.setCompletedTasks((int) tasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count());
        stat.setInProgressTasks((int) tasks.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count());
        stat.setPendingTasks((int) tasks.stream().filter(t -> "PENDING".equals(t.getStatus())).count());
        stat.setDelayedTasks((int) tasks.stream().filter(t -> "DELAYED".equals(t.getStatus())).count());
        stat.setProgress(project.getProgress());
        stat.setTotalMilestones(milestones.size());
        stat.setCompletedMilestones((int) milestones.stream().filter(m -> "COMPLETED".equals(m.getStatus())).count());
        stat.setMemberCount(members.size());
        return stat;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long projectId) {
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>().eq(Task::getProjectId, projectId));
        if (CollUtil.isEmpty(tasks)) {
            return;
        }
        double avgProgress = tasks.stream().mapToDouble(t -> t.getProgress() != null ? t.getProgress() : 0.0).average().orElse(0.0);
        Project project = getById(projectId);
        if (project != null) {
            project.setProgress(Math.round(avgProgress * 100.0) / 100.0);
            updateById(project);
        }
    }

    private void applyTemplate(Long projectId, Long templateId) {
        List<TemplateTask> templateTasks = templateTaskMapper.selectList(
                new LambdaQueryWrapper<TemplateTask>().eq(TemplateTask::getTemplateId, templateId).orderByAsc(TemplateTask::getSortOrder));
        if (CollUtil.isEmpty(templateTasks)) {
            return;
        }
        Map<Long, Long> idMap = new HashMap<>();
        for (TemplateTask tt : templateTasks) {
            Task task = new Task();
            task.setProjectId(projectId);
            task.setParentId(tt.getParentId() == 0 ? null : idMap.get(tt.getParentId()));
            task.setTaskCode("TK" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000)));
            task.setTaskName(tt.getTaskName());
            task.setTaskType(tt.getTaskType());
            task.setSortOrder(tt.getSortOrder());
            task.setEstimatedHours(tt.getEstimatedHours());
            task.setStatus("PENDING");
            task.setProgress(0.0);
            task.setLevel(tt.getLevel());
            taskMapper.insert(task);
            idMap.put(tt.getId(), task.getId());
        }
        log.info("Applied template {} to project {}, created {} tasks", templateId, projectId, templateTasks.size());
    }

    private ProjectVO toVO(Project project) {
        ProjectVO vo = BeanUtil.copyProperties(project, ProjectVO.class);
        List<ProjectProduct> products = projectProductMapper.selectList(
                new LambdaQueryWrapper<ProjectProduct>().eq(ProjectProduct::getProjectId, project.getId()));
        vo.setProducts(products.stream().map(p -> {
            ProjectVO.ProjectProductVO pp = new ProjectVO.ProjectProductVO();
            pp.setId(p.getId());
            pp.setProductId(p.getProductId());
            pp.setProductName(p.getProductName());
            pp.setProductCode(p.getProductCode());
            return pp;
        }).collect(Collectors.toList()));
        List<ProjectMember> members = projectMemberMapper.selectList(
                new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getProjectId, project.getId()));
        vo.setMembers(members.stream().map(m -> {
            ProjectVO.ProjectMemberVO pm = new ProjectVO.ProjectMemberVO();
            pm.setId(m.getId());
            pm.setUserId(m.getUserId());
            pm.setUserName(m.getUserName());
            pm.setRole(m.getRole());
            pm.setDepartment(m.getDepartment());
            return pm;
        }).collect(Collectors.toList()));
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>().eq(Task::getProjectId, project.getId()));
        vo.setTaskCount(tasks.size());
        vo.setCompletedTaskCount((int) taskMapper.selectList(new LambdaQueryWrapper<Task>().eq(Task::getProjectId, project.getId()).eq(Task::getStatus, "COMPLETED")).size());
        return vo;
    }

    private synchronized String generateCode() {
        return "PJ" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000));
    }
}