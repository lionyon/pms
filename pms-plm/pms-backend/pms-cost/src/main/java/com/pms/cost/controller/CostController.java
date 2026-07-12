package com.pms.cost.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.CostCreateDTO;
import com.pms.cost.dto.CostQueryDTO;
import com.pms.cost.service.CostService;
import com.pms.cost.vo.CostVO;
import com.pms.cost.vo.ProductCostVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/cost")
@RequiredArgsConstructor
public class CostController {

    private final CostService costService;

    @GetMapping("/page")
    public Page<CostVO> page(@Valid CostQueryDTO dto) {
        return costService.page(dto);
    }

    @GetMapping("/{id}")
    public CostVO getById(@PathVariable Long id) {
        return costService.getById(id);
    }

    @PostMapping
    public CostVO create(@Valid @RequestBody CostCreateDTO dto) {
        return costService.create(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        costService.delete(id);
    }

    @GetMapping("/product/{productCode}")
    public ProductCostVO getProductCost(@PathVariable String productCode) {
        return costService.getProductCost(productCode);
    }

    @PostMapping("/product/{productCode}/snapshot")
    public void takeSnapshot(@PathVariable String productCode) {
        costService.takeSnapshot(productCode);
    }

    @GetMapping("/product/page")
    public Page<ProductCostVO> pageProductCost(@RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize,
                                                @RequestParam(required = false) String productCode) {
        return costService.pageProductCost(pageNum, pageSize, productCode);
    }
}