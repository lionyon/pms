package com.pms.change.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.change.dto.*;
import com.pms.change.entity.ApprovalFlowConfig;
import com.pms.change.service.ApprovalFlowConfigService;
import com.pms.change.service.ChangeService;
import com.pms.change.vo.ChangeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/change")
@RequiredArgsConstructor
public class ChangeController {

    private final ChangeService changeService;
    private final ApprovalFlowConfigService approvalFlowConfigService;

    @GetMapping("/page")
    public Page<ChangeVO> page(@Valid ChangeQueryDTO dto) {
        return changeService.page(dto);
    }

    @GetMapping("/{id}")
    public ChangeVO getById(@PathVariable Long id) {
        return changeService.getById(id);
    }

    @PostMapping
    public ChangeVO create(@Valid @RequestBody ChangeCreateDTO dto) {
        return changeService.create(dto);
    }

    @PutMapping
    public ChangeVO update(@Valid @RequestBody ChangeUpdateDTO dto) {
        return changeService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        changeService.delete(id);
    }

    @PostMapping("/{id}/start-process")
    public void startProcess(@PathVariable Long id) {
        changeService.startProcess(id);
    }

    @PostMapping("/approve")
    public void approve(@Valid @RequestBody ApprovalDTO dto) {
        changeService.approve(dto);
    }

    @PostMapping("/{id}/cancel")
    public void cancel(@PathVariable Long id) {
        changeService.cancel(id);
    }

    @PostMapping("/{id}/implement")
    public void implement(@PathVariable Long id, @RequestParam String implementResult) {
        changeService.implement(id, implementResult);
    }

    @PostMapping("/{id}/revoke")
    public void revoke(@PathVariable Long id) {
        changeService.revoke(id);
    }

    @GetMapping("/flow-config/page")
    public Page<ApprovalFlowConfig> flowConfigPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        return approvalFlowConfigService.page(pageNum, pageSize);
    }

    @GetMapping("/flow-config/{id}")
    public ApprovalFlowConfig flowConfigGetById(@PathVariable Long id) {
        return approvalFlowConfigService.getById(id);
    }

    @PostMapping("/flow-config")
    public ApprovalFlowConfig flowConfigCreate(@Valid @RequestBody FlowConfigDTO dto) {
        return approvalFlowConfigService.create(dto);
    }

    @PutMapping("/flow-config")
    public ApprovalFlowConfig flowConfigUpdate(@Valid @RequestBody FlowConfigDTO dto) {
        return approvalFlowConfigService.update(dto);
    }

    @DeleteMapping("/flow-config/{id}")
    public void flowConfigDelete(@PathVariable Long id) {
        approvalFlowConfigService.delete(id);
    }

    @GetMapping("/flow-config/by-type/{changeType}")
    public List<ApprovalFlowConfig> flowConfigByType(@PathVariable String changeType) {
        return approvalFlowConfigService.getByChangeType(changeType);
    }
}