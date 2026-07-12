package com.pms.sample.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.sample.dto.AnalysisConfigDTO;
import com.pms.sample.entity.AnalysisConfig;

import java.util.List;

public interface AnalysisConfigService extends IService<AnalysisConfig> {
    AnalysisConfig create(AnalysisConfigDTO dto);
    AnalysisConfig update(AnalysisConfigDTO dto);
    void delete(Long id);
    AnalysisConfig getById(Long id);
    List<AnalysisConfig> listAll();
    void batchUpdateTolerance(List<AnalysisConfigDTO> configs);
}