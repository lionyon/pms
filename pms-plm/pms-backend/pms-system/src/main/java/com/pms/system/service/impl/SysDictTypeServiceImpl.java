package com.pms.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.entity.SysDictType;
import com.pms.system.mapper.SysDictTypeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class SysDictTypeServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> {

    @Autowired
    private SysDictTypeMapper dictTypeMapper;
    @Autowired
    private RedisUtils redisUtils;

    @Transactional(rollbackFor = Exception.class)
    public void createDictType(SysDictType dictType) {
        if (dictType == null) {
            throw new BusinessException("参数不能为空");
        }
        SysDictType exist = dictTypeMapper.selectOne(new LambdaQueryWrapper<SysDictType>().eq(SysDictType::getDictType, dictType.getDictType()));
        if (exist != null) {
            throw new BusinessException("字典类型已存在");
        }
        dictTypeMapper.insert(dictType);
        redisUtils.delete(Constants.SYS_DICT_KEY + dictType.getDictType());
        log.info("DictType created: {}", dictType.getDictName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDictType(SysDictType dictType) {
        if (dictType == null || dictType.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        dictTypeMapper.updateById(dictType);
        redisUtils.delete(Constants.SYS_DICT_KEY + dictType.getDictType());
        log.info("DictType updated: {}", dictType.getDictName());
    }
}