package com.pms.sample.controller;

import com.pms.common.util.R;
import com.pms.sample.dto.AnalysisCompareDTO;
import com.pms.sample.dto.AnalysisRequestDTO;
import com.pms.sample.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/full-compare")
    public R<?> fullCompare(@Valid @RequestBody AnalysisRequestDTO dto) {
        return R.ok(analysisService.fullCompare(dto));
    }

    @PostMapping("/base-compare")
    public R<?> baseCompare(@Valid @RequestBody AnalysisRequestDTO dto) {
        return R.ok(analysisService.baseCompare(dto));
    }

    @PostMapping("/pairwise-compare")
    public R<?> pairwiseCompare(@Valid @RequestBody AnalysisCompareDTO dto) {
        return R.ok(analysisService.pairwiseCompare(dto));
    }

    @PostMapping("/report/{analysisId}")
    public R<?> generateReport(@PathVariable Long analysisId) {
        return R.ok(analysisService.generateReport(analysisId));
    }

    @GetMapping("/report/{reportId}")
    public R<?> getReport(@PathVariable Long reportId) {
        return R.ok(analysisService.getReport(reportId));
    }

    @GetMapping("/reports")
    public R<?> listReports() {
        return R.ok(analysisService.listReports());
    }

    @DeleteMapping("/report/{reportId}")
    public R<?> deleteReport(@PathVariable Long reportId) {
        analysisService.deleteReport(reportId);
        return R.ok();
    }
}