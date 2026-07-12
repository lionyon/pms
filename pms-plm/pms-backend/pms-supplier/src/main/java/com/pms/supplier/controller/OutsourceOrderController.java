package com.pms.supplier.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.supplier.dto.AcceptanceDTO;
import com.pms.supplier.dto.OutsourceOrderCreateDTO;
import com.pms.supplier.dto.OutsourceOrderQueryDTO;
import com.pms.supplier.service.OutsourceOrderService;
import com.pms.supplier.vo.OutsourceOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/outsource-order")
@RequiredArgsConstructor
public class OutsourceOrderController {

    private final OutsourceOrderService outsourceOrderService;

    @GetMapping("/page")
    public Page<OutsourceOrderVO> page(@Valid OutsourceOrderQueryDTO dto) {
        return outsourceOrderService.page(dto);
    }

    @GetMapping("/{id}")
    public OutsourceOrderVO getById(@PathVariable Long id) {
        return outsourceOrderService.getById(id);
    }

    @PostMapping
    public OutsourceOrderVO create(@Valid @RequestBody OutsourceOrderCreateDTO dto) {
        return outsourceOrderService.create(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        outsourceOrderService.delete(id);
    }

    @PutMapping("/{orderId}/progress")
    public void updateProgress(@PathVariable Long orderId, @RequestParam Integer progress) {
        outsourceOrderService.updateProgress(orderId, progress);
    }

    @PostMapping("/accept")
    public void accept(@Valid @RequestBody AcceptanceDTO dto) {
        outsourceOrderService.accept(dto);
    }

    @PutMapping("/{orderId}/status")
    public void updateStatus(@PathVariable Long orderId, @RequestParam String status) {
        outsourceOrderService.updateStatus(orderId, status);
    }
}