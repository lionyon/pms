package com.pms.cost.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.BudgetDTO;
import com.pms.cost.service.BudgetService;
import com.pms.cost.vo.BudgetVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;

@Slf4j
@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/page")
    public Page<BudgetVO> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String budgetName,
                               @RequestParam(required = false) String status) {
        return budgetService.page(pageNum, pageSize, budgetName, status);
    }

    @GetMapping("/{id}")
    public BudgetVO getById(@PathVariable Long id) {
        return budgetService.getById(id);
    }

    @PostMapping
    public BudgetVO create(@Valid @RequestBody BudgetDTO dto) {
        return budgetService.create(dto);
    }

    @PutMapping
    public BudgetVO update(@Valid @RequestBody BudgetDTO dto) {
        return budgetService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        budgetService.delete(id);
    }

    @PutMapping("/{budgetId}/actual-amount")
    public void updateActualAmount(@PathVariable Long budgetId, @RequestParam BigDecimal amount) {
        budgetService.updateActualAmount(budgetId, amount);
    }
}