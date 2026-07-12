package com.pms.sample.controller;

import com.pms.common.util.R;
import com.pms.sample.dto.AnalysisConfigDTO;
import com.pms.sample.service.AnalysisConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/analysis-config")
@RequiredArgsConstructor
public class AnalysisConfigController {

    private final AnalysisConfigService analysisConfigService;

    @PostMapping
    public R<?> create(@Valid @RequestBody AnalysisConfigDTO dto) {
        return R.ok(analysisConfigService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody AnalysisConfigDTO dto) {
        return R.ok(analysisConfigService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        analysisConfigService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(analysisConfigService.getById(id));
    }

    @GetMapping("/all")
    public R<?> listAll() {
        return R.ok(analysisConfigService.listAll());
    }

    @PutMapping("/batch-tolerance")
    public R<?> batchUpdateTolerance(@RequestBody List<AnalysisConfigDTO> configs) {
        analysisConfigService.batchUpdateTolerance(configs);
        return R.ok();
    }
}