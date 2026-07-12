package com.pms.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.entity.SysConfig;
import com.pms.system.mapper.SysConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> {

    @Autowired
    private SysConfigMapper configMapper;
    @Autowired
    private RedisUtils redisUtils;

    public String getConfigValueByKey(String configKey) {
        if (configKey == null || configKey.isEmpty()) {
            return null;
        }
        Object cached = redisUtils.get(Constants.SYS_CONFIG_KEY + configKey);
        if (cached != null) {
            return cached.toString();
        }
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, configKey));
        if (config != null) {
            redisUtils.set(Constants.SYS_CONFIG_KEY + configKey, config.getConfigValue());
            return config.getConfigValue();
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public void createConfig(SysConfig config) {
        if (config == null) {
            throw new BusinessException("参数不能为空");
        }
        configMapper.insert(config);
        redisUtils.delete(Constants.SYS_CONFIG_KEY + config.getConfigKey());
        log.info("Config created: {}", config.getConfigName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(SysConfig config) {
        if (config == null || config.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        configMapper.updateById(config);
        redisUtils.delete(Constants.SYS_CONFIG_KEY + config.getConfigKey());
        log.info("Config updated: {}", config.getConfigName());
    }

    public void refreshCache() {
        List<SysConfig> configs = configMapper.selectList(null);
        if (configs != null) {
            for (SysConfig config : configs) {
                redisUtils.set(Constants.SYS_CONFIG_KEY + config.getConfigKey(), config.getConfigValue());
            }
        }
        log.info("Config cache refreshed");
    }
}