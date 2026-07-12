package com.pms.bom.controller;

import com.pms.bom.dto.*;
import com.pms.bom.service.BomService;
import com.pms.common.util.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/bom")
@RequiredArgsConstructor
public class BomController {

    private final BomService bomService;

    @PostMapping
    public R<?> create(@Valid @RequestBody BomCreateDTO dto) {
        return R.ok(bomService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody BomUpdateDTO dto) {
        return R.ok(bomService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        bomService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(bomService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody BomQueryDTO dto) {
        return R.ok(bomService.list(dto));
    }

    @GetMapping("/tree/{bomId}")
    public R<?> buildTree(@PathVariable Long bomId) {
        return R.ok(bomService.buildTree(bomId));
    }

    @PostMapping("/copy/{bomId}")
    public R<?> copy(@PathVariable Long bomId) {
        return R.ok(bomService.copy(bomId));
    }

    @PostMapping("/version/{bomId}")
    public R<?> createNewVersion(@PathVariable Long bomId) {
        return R.ok(bomService.createNewVersion(bomId));
    }

    @PostMapping("/compare")
    public R<?> compare(@Valid @RequestBody BomCompareDTO dto) {
        return R.ok(bomService.compare(dto));
    }

    @GetMapping("/explode/{bomId}")
    public R<?> explode(@PathVariable Long bomId, @RequestParam Long itemId) {
        return R.ok(bomService.explode(bomId, itemId));
    }

    @GetMapping("/where-used/{partId}")
    public R<?> findWhereUsed(@PathVariable Long partId) {
        return R.ok(bomService.findWhereUsed(partId));
    }

    @PostMapping("/import")
    public R<?> importBom(@Valid @RequestBody BomCreateDTO dto) {
        bomService.importBom(dto);
        return R.ok();
    }

    @GetMapping("/export/{bomId}")
    public void exportBom(@PathVariable Long bomId, HttpServletResponse response) {
        bomService.exportBom(bomId, response);
    }
}