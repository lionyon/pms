package com.pms.sample.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.sample.dto.AnalysisConfigDTO;
import com.pms.sample.entity.AnalysisConfig;
import com.pms.sample.mapper.AnalysisConfigMapper;
import com.pms.sample.service.AnalysisConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisConfigServiceImpl extends ServiceImpl<AnalysisConfigMapper, AnalysisConfig> implements AnalysisConfigService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "analysisConfig", allEntries = true)
    public AnalysisConfig create(AnalysisConfigDTO dto) {
        AnalysisConfig config = BeanUtil.copyProperties(dto, AnalysisConfig.class);
        if (config.getStatus() == null) {
            config.setStatus(1);
        }
        save(config);
        log.info("Created analysis config: {}", config.getConfigName());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "analysisConfig", allEntries = true)
    public AnalysisConfig update(AnalysisConfigDTO dto) {
        AnalysisConfig config = getById(dto.getId());
        if (config == null) {
            throw new BusinessException("分析配置不存在");
        }
        BeanUtil.copyProperties(dto, config, "id", "createTime", "createBy", "deleted");
        updateById(config);
        log.info("Updated analysis config: {}", config.getConfigName());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "analysisConfig", allEntries = true)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("分析配置不存在");
        }
        removeById(id);
        log.info("Deleted analysis config: id={}", id);
    }

    @Override
    @Cacheable(value = "analysisConfig", key = "#id")
    public AnalysisConfig getById(Long id) {
        return super.getById(id);
    }

    @Override
    @Cacheable(value = "analysisConfig", key = "'all'")
    public List<AnalysisConfig> listAll() {
        return list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "analysisConfig", allEntries = true)
    public void batchUpdateTolerance(List<AnalysisConfigDTO> configs) {
        if (CollUtil.isEmpty(configs)) {
            throw new BusinessException("配置列表不能为空");
        }
        for (AnalysisConfigDTO dto : configs) {
            AnalysisConfig config = getById(dto.getId());
            if (config == null) {
                continue;
            }
            if (dto.getToleranceL() != null) config.setToleranceL(dto.getToleranceL());
            if (dto.getToleranceA() != null) config.setToleranceA(dto.getToleranceA());
            if (dto.getToleranceB() != null) config.setToleranceB(dto.getToleranceB());
            if (dto.getToleranceDeltaE() != null) config.setToleranceDeltaE(dto.getToleranceDeltaE());
            updateById(config);
        }
        log.info("Batch updated tolerances: {} configs", configs.size());
    }
}