package com.pms.mold.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.mold.dto.*;
import com.pms.mold.service.MoldService;
import com.pms.mold.vo.MoldVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/mold")
@RequiredArgsConstructor
public class MoldController {

    private final MoldService moldService;

    @GetMapping("/page")
    public Page<MoldVO> page(@Valid MoldQueryDTO dto) {
        return moldService.page(dto);
    }

    @GetMapping("/{id}")
    public MoldVO getById(@PathVariable Long id) {
        return moldService.getById(id);
    }

    @PostMapping
    public MoldVO create(@Valid @RequestBody MoldCreateDTO dto) {
        return moldService.create(dto);
    }

    @PutMapping
    public MoldVO update(@Valid @RequestBody MoldUpdateDTO dto) {
        return moldService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        moldService.delete(id);
    }

    @PostMapping("/lifecycle")
    public void lifecycleTransition(@Valid @RequestBody MoldLifecycleDTO dto) {
        moldService.lifecycleTransition(dto);
    }

    @PostMapping("/maintenance")
    public void addMaintenance(@Valid @RequestBody MoldMaintenanceDTO dto) {
        moldService.addMaintenance(dto);
    }

    @PostMapping("/trial")
    public void addTrial(@Valid @RequestBody MoldTrialDTO dto) {
        moldService.addTrial(dto);
    }

    @PutMapping("/maintenance/{maintenanceId}/complete")
    public void completeMaintenance(@PathVariable Long maintenanceId) {
        moldService.completeMaintenance(maintenanceId);
    }

    @PutMapping("/{moldId}/shot-count")
    public void updateShotCount(@PathVariable Long moldId, @RequestParam Integer shotCount) {
        moldService.updateShotCount(moldId, shotCount);
    }
}