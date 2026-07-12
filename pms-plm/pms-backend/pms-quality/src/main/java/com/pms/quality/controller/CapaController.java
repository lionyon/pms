package com.pms.quality.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.CapaCreateDTO;
import com.pms.quality.dto.CapaUpdateDTO;
import com.pms.quality.service.CapaService;
import com.pms.quality.vo.CapaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/capa")
@RequiredArgsConstructor
public class CapaController {

    private final CapaService capaService;

    @GetMapping("/page")
    public Page<CapaVO> page(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) String capaCode,
                             @RequestParam(required = false) String status) {
        return capaService.page(pageNum, pageSize, capaCode, status);
    }

    @GetMapping("/{id}")
    public CapaVO getById(@PathVariable Long id) {
        return capaService.getById(id);
    }

    @PostMapping
    public CapaVO create(@Valid @RequestBody CapaCreateDTO dto) {
        return capaService.create(dto);
    }

    @PutMapping
    public CapaVO update(@Valid @RequestBody CapaUpdateDTO dto) {
        return capaService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        capaService.delete(id);
    }

    @PostMapping("/{capaId}/verify")
    public void verify(@PathVariable Long capaId,
                       @RequestParam String verificationResult,
                       @RequestParam String verifier) {
        capaService.verify(capaId, verificationResult, verifier);
    }
}