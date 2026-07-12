package com.pms.project.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.project.dto.MilestoneDTO;
import com.pms.project.entity.Milestone;
import com.pms.project.mapper.MilestoneMapper;
import com.pms.project.service.MilestoneService;
import com.pms.project.vo.MilestoneStatVO;
import com.pms.project.vo.MilestoneVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MilestoneServiceImpl extends ServiceImpl<MilestoneMapper, Milestone> implements MilestoneService {

    private static final String[] MILESTONE_TYPES = {
            "项目立项", "需求确认", "方案设计", "样件开发",
            "测试验证", "试产", "量产批准", "项目结项"
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MilestoneVO create(MilestoneDTO dto) {
        Milestone milestone = BeanUtil.copyProperties(dto, Milestone.class);
        milestone.setMilestoneCode("MS" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000)));
        save(milestone);
        log.info("Created milestone: {}", milestone.getMilestoneName());
        return toVO(milestone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MilestoneVO update(MilestoneDTO dto) {
        Milestone milestone = getById(dto.getId());
        if (milestone == null) {
            throw new BusinessException("里程碑不存在");
        }
        BeanUtil.copyProperties(dto, milestone, "id", "milestoneCode", "createTime", "createBy", "deleted");
        updateById(milestone);
        return toVO(milestone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("里程碑不存在");
        }
        removeById(id);
    }

    @Override
    public MilestoneVO getById(Long id) {
        Milestone m = super.getById(id);
        return m == null ? null : toVO(m);
    }

    @Override
    public List<MilestoneVO> listByProject(Long projectId) {
        return list(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getProjectId, projectId)
                .orderByAsc(Milestone::getSeqNo))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInit(Long projectId) {
        long count = count(new LambdaQueryWrapper<Milestone>().eq(Milestone::getProjectId, projectId));
        if (count > 0) {
            return;
        }
        for (int i = 0; i < MILESTONE_TYPES.length; i++) {
            MilestoneDTO dto = new MilestoneDTO();
            dto.setProjectId(projectId);
            dto.setMilestoneName(MILESTONE_TYPES[i]);
            dto.setMilestoneType(MILESTONE_TYPES[i]);
            dto.setSeqNo(i + 1);
            dto.setStatus("PENDING");
            create(dto);
        }
        log.info("Batch initialized {} milestones for project {}", MILESTONE_TYPES.length, projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        Milestone milestone = getById(id);
        if (milestone == null) {
            throw new BusinessException("里程碑不存在");
        }
        milestone.setStatus(status);
        if ("COMPLETED".equals(status)) {
            milestone.setActualDate(LocalDate.now());
        }
        updateById(milestone);
    }

    @Override
    public MilestoneStatVO getStat(Long projectId) {
        List<Milestone> milestones = list(new LambdaQueryWrapper<Milestone>().eq(Milestone::getProjectId, projectId));
        MilestoneStatVO stat = new MilestoneStatVO();
        stat.setProjectId(projectId);
        stat.setTotal(milestones.size());
        stat.setCompleted((int) milestones.stream().filter(m -> "COMPLETED".equals(m.getStatus())).count());
        stat.setPending(stat.getTotal() - stat.getCompleted());
        stat.setCompletionRate(stat.getTotal() > 0 ? Math.round(stat.getCompleted() * 10000.0 / stat.getTotal()) / 100.0 : 0.0);
        return stat;
    }

    private MilestoneVO toVO(Milestone m) {
        return BeanUtil.copyProperties(m, MilestoneVO.class);
    }
}