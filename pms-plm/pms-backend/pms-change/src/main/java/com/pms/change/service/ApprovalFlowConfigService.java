package com.pms.change.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.change.dto.FlowConfigDTO;
import com.pms.change.entity.ApprovalFlowConfig;

import java.util.List;

public interface ApprovalFlowConfigService {

    Page<ApprovalFlowConfig> page(Integer pageNum, Integer pageSize);

    ApprovalFlowConfig getById(Long id);

    ApprovalFlowConfig create(FlowConfigDTO dto);

    ApprovalFlowConfig update(FlowConfigDTO dto);

    void delete(Long id);

    List<ApprovalFlowConfig> getByChangeType(String changeType);
}