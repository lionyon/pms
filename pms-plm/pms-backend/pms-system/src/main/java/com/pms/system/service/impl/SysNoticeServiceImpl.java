package com.pms.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.system.entity.SysNotice;
import com.pms.system.mapper.SysNoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> {

    @Transactional(rollbackFor = Exception.class)
    public void createNotice(SysNotice notice) {
        if (notice == null) {
            throw new BusinessException("参数不能为空");
        }
        baseMapper.insert(notice);
        log.info("Notice created: {}", notice.getNoticeTitle());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateNotice(SysNotice notice) {
        if (notice == null || notice.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        baseMapper.updateById(notice);
        log.info("Notice updated: {}", notice.getNoticeTitle());
    }
}