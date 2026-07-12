package com.pms.cost.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.BudgetDTO;
import com.pms.cost.vo.BudgetVO;

public interface BudgetService {

    Page<BudgetVO> page(Integer pageNum, Integer pageSize, String budgetName, String status);

    BudgetVO getById(Long id);

    BudgetVO create(BudgetDTO dto);

    BudgetVO update(BudgetDTO dto);

    void delete(Long id);

    void updateActualAmount(Long budgetId, java.math.BigDecimal amount);
}