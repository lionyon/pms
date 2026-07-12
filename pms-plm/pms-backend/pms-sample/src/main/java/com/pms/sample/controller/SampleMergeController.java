package com.pms.sample.controller;

import com.pms.common.util.R;
import com.pms.sample.dto.MergeRequestDTO;
import com.pms.sample.service.SampleMergeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/sample-merge")
@RequiredArgsConstructor
public class SampleMergeController {

    private final SampleMergeService sampleMergeService;

    @PostMapping("/merge")
    public R<?> merge(@Valid @RequestBody MergeRequestDTO dto) {
        return R.ok(sampleMergeService.merge(dto));
    }

    @PostMapping("/preview")
    public R<?> preview(@Valid @RequestBody MergeRequestDTO dto) {
        return R.ok(sampleMergeService.preview(dto));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(sampleMergeService.getById(id));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        sampleMergeService.delete(id);
        return R.ok();
    }
}