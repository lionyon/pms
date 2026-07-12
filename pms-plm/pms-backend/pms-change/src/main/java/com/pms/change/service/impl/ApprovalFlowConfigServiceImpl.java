package com.pms.change.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.change.dto.FlowConfigDTO;
import com.pms.change.entity.ApprovalFlowConfig;
import com.pms.change.mapper.ApprovalFlowConfigMapper;
import com.pms.change.service.ApprovalFlowConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalFlowConfigServiceImpl extends ServiceImpl<ApprovalFlowConfigMapper, ApprovalFlowConfig>
        implements ApprovalFlowConfigService {

    private final ApprovalFlowConfigMapper approvalFlowConfigMapper;

    @Override
    public Page<ApprovalFlowConfig> page(Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ApprovalFlowConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ApprovalFlowConfig::getOrderNo);
        return approvalFlowConfigMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public ApprovalFlowConfig getById(Long id) {
        return approvalFlowConfigMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApprovalFlowConfig create(FlowConfigDTO dto) {
        ApprovalFlowConfig config = new ApprovalFlowConfig();
        BeanUtil.copyProperties(dto, config);
        if (config.getIsActive() == null) {
            config.setIsActive(true);
        }
        approvalFlowConfigMapper.insert(config);
        log.info("创建审批流程配置: {}", config.getFlowName());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApprovalFlowConfig update(FlowConfigDTO dto) {
        ApprovalFlowConfig config = approvalFlowConfigMapper.selectById(dto.getId());
        if (config == null) {
            throw new RuntimeException("审批流程配置不存在");
        }
        BeanUtil.copyProperties(dto, config);
        approvalFlowConfigMapper.updateById(config);
        log.info("更新审批流程配置: {}", config.getFlowName());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ApprovalFlowConfig config = approvalFlowConfigMapper.selectById(id);
        if (config == null) {
            throw new RuntimeException("审批流程配置不存在");
        }
        approvalFlowConfigMapper.deleteById(id);
        log.info("删除审批流程配置: {}", config.getFlowName());
    }

    @Override
    public List<ApprovalFlowConfig> getByChangeType(String changeType) {
        return approvalFlowConfigMapper.selectList(
                new LambdaQueryWrapper<ApprovalFlowConfig>()
                        .eq(ApprovalFlowConfig::getChangeType, changeType)
                        .eq(ApprovalFlowConfig::getIsActive, true)
                        .orderByAsc(ApprovalFlowConfig::getOrderNo));
    }
}