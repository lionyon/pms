package com.pms.supplier.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.supplier.dto.*;
import com.pms.supplier.service.SupplierService;
import com.pms.supplier.vo.SupplierVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping("/page")
    public Page<SupplierVO> page(@Valid SupplierQueryDTO dto) {
        return supplierService.page(dto);
    }

    @GetMapping("/{id}")
    public SupplierVO getById(@PathVariable Long id) {
        return supplierService.getById(id);
    }

    @PostMapping
    public SupplierVO create(@Valid @RequestBody SupplierCreateDTO dto) {
        return supplierService.create(dto);
    }

    @PutMapping
    public SupplierVO update(@Valid @RequestBody SupplierCreateDTO dto) {
        return supplierService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        supplierService.delete(id);
    }

    @PostMapping("/evaluate")
    public void evaluate(@Valid @RequestBody EvaluationDTO dto) {
        supplierService.evaluate(dto);
    }

    @PutMapping("/{supplierId}/rank")
    public void updateRank(@PathVariable Long supplierId, @RequestParam Integer rank) {
        supplierService.updateRank(supplierId, rank);
    }
}