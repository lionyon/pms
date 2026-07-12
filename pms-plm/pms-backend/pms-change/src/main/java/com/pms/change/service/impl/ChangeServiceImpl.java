package com.pms.change.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.change.dto.*;
import com.pms.change.entity.*;
import com.pms.change.mapper.*;
import com.pms.change.service.ChangeService;
import com.pms.change.vo.ChangeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeServiceImpl extends ServiceImpl<ChangeOrderMapper, ChangeOrder> implements ChangeService {

    private final ChangeOrderMapper changeOrderMapper;
    private final ChangeApprovalMapper changeApprovalMapper;
    private final ChangeAffectedMapper changeAffectedMapper;
    private final ChangeNotificationMapper changeNotificationMapper;
    private final RuntimeService runtimeService;
    private final TaskService taskService;

    @Override
    public Page<ChangeVO> page(ChangeQueryDTO dto) {
        LambdaQueryWrapper<ChangeOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getChangeCode())) {
            wrapper.like(ChangeOrder::getChangeCode, dto.getChangeCode());
        }
        if (StringUtils.hasText(dto.getChangeType())) {
            wrapper.eq(ChangeOrder::getChangeType, dto.getChangeType());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(ChangeOrder::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getApplicant())) {
            wrapper.like(ChangeOrder::getApplicant, dto.getApplicant());
        }
        if (dto.getApplyDateStart() != null) {
            wrapper.ge(ChangeOrder::getApplyDate, dto.getApplyDateStart());
        }
        if (dto.getApplyDateEnd() != null) {
            wrapper.le(ChangeOrder::getApplyDate, dto.getApplyDateEnd());
        }
        wrapper.orderByDesc(ChangeOrder::getCreateTime);

        Page<ChangeOrder> page = changeOrderMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        Page<ChangeVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<ChangeVO> vos = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        result.setRecords(vos);
        return result;
    }

    @Override
    public ChangeVO getById(Long id) {
        ChangeOrder order = changeOrderMapper.selectById(id);
        if (order == null) {
            return null;
        }
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChangeVO create(ChangeCreateDTO dto) {
        ChangeOrder order = new ChangeOrder();
        BeanUtil.copyProperties(dto, order);
        order.setChangeCode(generateChangeCode());
        order.setStatus("DRAFT");
        order.setApplyDate(LocalDate.now());
        changeOrderMapper.insert(order);

        // Save affected items
        if (dto.getAffectedItems() != null) {
            for (ChangeAffectedItemDTO item : dto.getAffectedItems()) {
                ChangeAffected affected = new ChangeAffected();
                affected.setChangeId(order.getId());
                BeanUtil.copyProperties(item, affected);
                changeAffectedMapper.insert(affected);
            }
        }

        log.info("创建变更单: {}", order.getChangeCode());
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChangeVO update(ChangeUpdateDTO dto) {
        ChangeOrder order = changeOrderMapper.selectById(dto.getId());
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        BeanUtil.copyProperties(dto, order);
        changeOrderMapper.updateById(order);
        log.info("更新变更单: {}", order.getChangeCode());
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ChangeOrder order = changeOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        if (!"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("只有草稿状态的变更单可以删除");
        }
        changeOrderMapper.deleteById(id);
        log.info("删除变更单: {}", order.getChangeCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProcess(Long changeId) {
        ChangeOrder order = changeOrderMapper.selectById(changeId);
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        if (!"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不允许启动审批流程");
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("changeId", order.getId().toString());
        variables.put("changeType", order.getChangeType());
        variables.put("applicant", order.getApplicant());

        String processDefKey = "changeApproval";
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService.startProcessInstanceByKey(processDefKey, variables);

        order.setProcessInstanceId(processInstance.getId());
        order.setStatus("APPROVING");
        changeOrderMapper.updateById(order);

        // Send notification
        ChangeNotification notification = new ChangeNotification();
        notification.setChangeId(order.getId());
        notification.setRecipient(order.getApplicant());
        notification.setNotifyType("PROCESS_START");
        notification.setNotifyContent("变更单 " + order.getChangeCode() + " 已提交审批");
        notification.setIsRead(false);
        changeNotificationMapper.insert(notification);

        log.info("启动变更审批流程: {} -> processInstanceId: {}", order.getChangeCode(), processInstance.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApprovalDTO dto) {
        ChangeOrder order = changeOrderMapper.selectById(dto.getChangeId());
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }

        Task task = taskService.createTaskQuery().taskId(dto.getTaskId()).singleResult();
        if (task == null) {
            throw new RuntimeException("审批任务不存在");
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", "APPROVED".equals(dto.getApproveResult()));

        taskService.complete(dto.getTaskId(), variables);

        // Save approval record
        ChangeApproval approval = new ChangeApproval();
        approval.setChangeId(order.getId());
        approval.setTaskId(dto.getTaskId());
        approval.setApprover(task.getAssignee());
        approval.setApproveResult(dto.getApproveResult());
        approval.setApproveComment(dto.getApproveComment());
        approval.setApproveTime(LocalDateTime.now());
        changeApprovalMapper.insert(approval);

        // Check if process is completed
        List<Task> remainingTasks = taskService.createTaskQuery()
                .processInstanceId(order.getProcessInstanceId()).list();
        if (remainingTasks.isEmpty()) {
            order.setStatus("APPROVED");
            order.setCurrentApprover(null);
        } else {
            order.setCurrentApprover(remainingTasks.get(0).getAssignee());
        }
        changeOrderMapper.updateById(order);

        // Send notification
        ChangeNotification notification = new ChangeNotification();
        notification.setChangeId(order.getId());
        notification.setRecipient(order.getApplicant());
        notification.setNotifyType("APPROVAL_RESULT");
        notification.setNotifyContent("变更单 " + order.getChangeCode() + " 审批结果: " + dto.getApproveResult());
        notification.setIsRead(false);
        changeNotificationMapper.insert(notification);

        log.info("变更审批完成: {} -> result: {}", order.getChangeCode(), dto.getApproveResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long changeId) {
        ChangeOrder order = changeOrderMapper.selectById(changeId);
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        if (!"APPROVING".equals(order.getStatus()) && !"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不允许撤销");
        }

        if (order.getProcessInstanceId() != null) {
            runtimeService.deleteProcessInstance(order.getProcessInstanceId(), "主动撤销");
        }

        order.setStatus("CANCELLED");
        changeOrderMapper.updateById(order);

        log.info("变更单已撤销: {}", order.getChangeCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void implement(Long changeId, String implementResult) {
        ChangeOrder order = changeOrderMapper.selectById(changeId);
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("只有已审批的变更单可以实施");
        }

        order.setStatus("IMPLEMENTED");
        order.setImplementDate(LocalDate.now());
        order.setImplementResult(implementResult);
        changeOrderMapper.updateById(order);

        log.info("变更单已实施: {}", order.getChangeCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long changeId) {
        ChangeOrder order = changeOrderMapper.selectById(changeId);
        if (order == null) {
            throw new RuntimeException("变更单不存在");
        }
        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("只有已审批的变更单可以撤回");
        }

        order.setStatus("REVOKED");
        changeOrderMapper.updateById(order);

        log.info("变更单已撤回: {}", order.getChangeCode());
    }

    private ChangeVO toVO(ChangeOrder order) {
        ChangeVO vo = new ChangeVO();
        BeanUtil.copyProperties(order, vo);

        List<ChangeAffected> affectedItems = changeAffectedMapper.selectList(
                new LambdaQueryWrapper<ChangeAffected>().eq(ChangeAffected::getChangeId, order.getId()));
        vo.setAffectedItems(affectedItems);

        List<ChangeApproval> approvals = changeApprovalMapper.selectList(
                new LambdaQueryWrapper<ChangeApproval>().eq(ChangeApproval::getChangeId, order.getId())
                        .orderByAsc(ChangeApproval::getApproveOrder));
        vo.setApprovals(approvals);

        return vo;
    }

    private String generateChangeCode() {
        return "CHG-" + System.currentTimeMillis();
    }
}