package com.pms.quality.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.NcrCreateDTO;
import com.pms.quality.dto.NcrUpdateDTO;
import com.pms.quality.service.NcrService;
import com.pms.quality.vo.NcrVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/ncr")
@RequiredArgsConstructor
public class NcrController {

    private final NcrService ncrService;

    @GetMapping("/page")
    public Page<NcrVO> page(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            @RequestParam(required = false) String ncrCode,
                            @RequestParam(required = false) String status) {
        return ncrService.page(pageNum, pageSize, ncrCode, status);
    }

    @GetMapping("/{id}")
    public NcrVO getById(@PathVariable Long id) {
        return ncrService.getById(id);
    }

    @PostMapping
    public NcrVO create(@Valid @RequestBody NcrCreateDTO dto) {
        return ncrService.create(dto);
    }

    @PutMapping
    public NcrVO update(@Valid @RequestBody NcrUpdateDTO dto) {
        return ncrService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ncrService.delete(id);
    }

    @PostMapping("/{ncrId}/process")
    public void process(@PathVariable Long ncrId,
                        @RequestParam String handler,
                        @RequestParam String disposition) {
        ncrService.process(ncrId, handler, disposition);
    }

    @PostMapping("/{ncrId}/close")
    public void close(@PathVariable Long ncrId) {
        ncrService.close(ncrId);
    }
}