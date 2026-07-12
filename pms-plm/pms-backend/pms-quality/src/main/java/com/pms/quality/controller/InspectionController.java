package com.pms.quality.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.InspectionCreateDTO;
import com.pms.quality.dto.InspectionQueryDTO;
import com.pms.quality.service.InspectionService;
import com.pms.quality.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/inspection")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @GetMapping("/incoming/page")
    public Page<IncomingInspectionVO> pageIncoming(@Valid InspectionQueryDTO dto) {
        return inspectionService.pageIncoming(dto);
    }

    @GetMapping("/incoming/{id}")
    public IncomingInspectionVO getIncomingById(@PathVariable Long id) {
        return inspectionService.getIncomingById(id);
    }

    @PostMapping("/incoming")
    public IncomingInspectionVO createIncoming(@Valid @RequestBody InspectionCreateDTO dto) {
        return inspectionService.createIncoming(dto);
    }

    @GetMapping("/trial/page")
    public Page<TrialInspectionVO> pageTrial(@Valid InspectionQueryDTO dto) {
        return inspectionService.pageTrial(dto);
    }

    @GetMapping("/trial/{id}")
    public TrialInspectionVO getTrialById(@PathVariable Long id) {
        return inspectionService.getTrialById(id);
    }

    @PostMapping("/trial")
    public TrialInspectionVO createTrial(@Valid @RequestBody InspectionCreateDTO dto) {
        return inspectionService.createTrial(dto);
    }

    @GetMapping("/assembly/page")
    public Page<AssemblyInspectionVO> pageAssembly(@Valid InspectionQueryDTO dto) {
        return inspectionService.pageAssembly(dto);
    }

    @GetMapping("/assembly/{id}")
    public AssemblyInspectionVO getAssemblyById(@PathVariable Long id) {
        return inspectionService.getAssemblyById(id);
    }

    @PostMapping("/assembly")
    public AssemblyInspectionVO createAssembly(@Valid @RequestBody InspectionCreateDTO dto) {
        return inspectionService.createAssembly(dto);
    }

    @GetMapping("/outgoing/page")
    public Page<OutgoingInspectionVO> pageOutgoing(@Valid InspectionQueryDTO dto) {
        return inspectionService.pageOutgoing(dto);
    }

    @GetMapping("/outgoing/{id}")
    public OutgoingInspectionVO getOutgoingById(@PathVariable Long id) {
        return inspectionService.getOutgoingById(id);
    }

    @PostMapping("/outgoing")
    public OutgoingInspectionVO createOutgoing(@Valid @RequestBody InspectionCreateDTO dto) {
        return inspectionService.createOutgoing(dto);
    }
}