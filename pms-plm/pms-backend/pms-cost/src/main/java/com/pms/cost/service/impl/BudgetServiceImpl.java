package com.pms.cost.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.BudgetDTO;
import com.pms.cost.entity.Budget;
import com.pms.cost.mapper.BudgetMapper;
import com.pms.cost.service.BudgetService;
import com.pms.cost.vo.BudgetVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetMapper budgetMapper;

    @Override
    public Page<BudgetVO> page(Integer pageNum, Integer pageSize, String budgetName, String status) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(budgetName)) {
            wrapper.like(Budget::getBudgetName, budgetName);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Budget::getStatus, status);
        }
        wrapper.orderByDesc(Budget::getCreateTime);
        Page<Budget> page = budgetMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<BudgetVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public BudgetVO getById(Long id) {
        Budget budget = budgetMapper.selectById(id);
        if (budget == null) return null;
        return toVO(budget);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BudgetVO create(BudgetDTO dto) {
        Budget budget = new Budget();
        BeanUtil.copyProperties(dto, budget);
        budget.setBudgetCode("BGT-" + System.currentTimeMillis());
        budget.setStatus("ACTIVE");
        budget.setActualAmount(BigDecimal.ZERO);
        budget.setRemainingAmount(dto.getBudgetAmount());
        budget.setUsageRate(BigDecimal.ZERO);
        budgetMapper.insert(budget);
        log.info("创建预算: {}", budget.getBudgetCode());
        return toVO(budget);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BudgetVO update(BudgetDTO dto) {
        Budget budget = budgetMapper.selectById(dto.getId());
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        BeanUtil.copyProperties(dto, budget);
        budget.setRemainingAmount(budget.getBudgetAmount().subtract(budget.getActualAmount()));
        if (budget.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            budget.setUsageRate(budget.getActualAmount()
                    .divide(budget.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        }
        budgetMapper.updateById(budget);
        log.info("更新预算: {}", budget.getBudgetCode());
        return toVO(budget);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Budget budget = budgetMapper.selectById(id);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        budgetMapper.deleteById(id);
        log.info("删除预算: {}", budget.getBudgetCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActualAmount(Long budgetId, BigDecimal amount) {
        Budget budget = budgetMapper.selectById(budgetId);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        budget.setActualAmount(budget.getActualAmount().add(amount));
        budget.setRemainingAmount(budget.getBudgetAmount().subtract(budget.getActualAmount()));
        if (budget.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            budget.setUsageRate(budget.getActualAmount()
                    .divide(budget.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        }
        if (budget.getRemainingAmount().compareTo(BigDecimal.ZERO) <= 0) {
            budget.setStatus("EXHAUSTED");
        }
        budgetMapper.updateById(budget);
        log.info("更新预算执行: {} -> actualAmount: {}, usageRate: {}%",
                budget.getBudgetCode(), budget.getActualAmount(), budget.getUsageRate());
    }

    private BudgetVO toVO(Budget budget) {
        BudgetVO vo = new BudgetVO();
        BeanUtil.copyProperties(budget, vo);
        return vo;
    }
}