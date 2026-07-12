package com.pms.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.entity.SysDictData;
import com.pms.system.mapper.SysDictDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> {

    @Autowired
    private SysDictDataMapper dictDataMapper;
    @Autowired
    private RedisUtils redisUtils;

    public List<SysDictData> getByDictType(String dictType) {
        if (dictType == null || dictType.isEmpty()) {
            return null;
        }
        return dictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, dictType)
                .eq(SysDictData::getStatus, 0)
                .orderByAsc(SysDictData::getSort));
    }

    @Transactional(rollbackFor = Exception.class)
    public void createDictData(SysDictData dictData) {
        if (dictData == null) {
            throw new BusinessException("参数不能为空");
        }
        dictDataMapper.insert(dictData);
        redisUtils.delete(Constants.SYS_DICT_KEY + dictData.getDictType());
        log.info("DictData created: {}", dictData.getDictLabel());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDictData(SysDictData dictData) {
        if (dictData == null || dictData.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        dictDataMapper.updateById(dictData);
        redisUtils.delete(Constants.SYS_DICT_KEY + dictData.getDictType());
        log.info("DictData updated: {}", dictData.getDictLabel());
    }
}