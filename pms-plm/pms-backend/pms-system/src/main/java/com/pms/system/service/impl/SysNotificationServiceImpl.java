package com.pms.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.system.entity.SysNotification;
import com.pms.system.mapper.SysNotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SysNotificationServiceImpl extends ServiceImpl<SysNotificationMapper, SysNotification> {

    @Transactional(rollbackFor = Exception.class)
    public void createNotification(SysNotification notification) {
        if (notification == null) {
            throw new BusinessException("参数不能为空");
        }
        baseMapper.insert(notification);
        log.info("Notification created: {}", notification.getTitle());
    }

    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        SysNotification notification = baseMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        notification.setReadStatus(1);
        baseMapper.updateById(notification);
    }
}