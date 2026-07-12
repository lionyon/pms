package com.pms.sample.controller;

import com.pms.common.util.R;
import com.pms.sample.dto.SampleCreateDTO;
import com.pms.sample.dto.SampleQueryDTO;
import com.pms.sample.dto.SampleUpdateDTO;
import com.pms.sample.service.SampleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/sample")
@RequiredArgsConstructor
@Validated
public class SampleController {

    private final SampleService sampleService;

    @PostMapping
    public R<?> create(@Valid @RequestBody SampleCreateDTO dto) {
        return R.ok(sampleService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody SampleUpdateDTO dto) {
        return R.ok(sampleService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        sampleService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(sampleService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody SampleQueryDTO dto) {
        return R.ok(sampleService.list(dto));
    }

    @PutMapping("/batch-status")
    public R<?> batchUpdateStatus(@RequestParam @NotEmpty List<Long> ids, @RequestParam String status) {
        sampleService.batchUpdateStatus(ids, status);
        return R.ok();
    }

    @PostMapping("/import")
    public R<?> batchImport(@RequestParam("file") MultipartFile file) {
        sampleService.batchImport(file);
        return R.ok();
    }

    @PostMapping("/export")
    public void batchExport(@RequestBody SampleQueryDTO dto, HttpServletResponse response) {
        sampleService.batchExport(dto, response);
    }

    @PostMapping("/upload")
    public R<?> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(sampleService.upload(file));
    }
}