package com.pms.product.controller;

import com.pms.common.util.R;
import com.pms.product.dto.ProductCreateDTO;
import com.pms.product.dto.ProductQueryDTO;
import com.pms.product.dto.ProductUpdateDTO;
import com.pms.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public R<?> create(@Valid @RequestBody ProductCreateDTO dto) {
        return R.ok(productService.create(dto));
    }

    @PutMapping
    public R<?> update(@Valid @RequestBody ProductUpdateDTO dto) {
        return R.ok(productService.update(dto));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        productService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(productService.getById(id));
    }

    @PostMapping("/list")
    public R<?> list(@RequestBody ProductQueryDTO dto) {
        return R.ok(productService.list(dto));
    }

    @PostMapping("/sample")
    public R<?> linkSample(@RequestParam Long productId, @RequestParam Long sampleId,
                           @RequestParam(required = false) String sampleCode,
                           @RequestParam(required = false) String sampleName) {
        productService.linkSample(productId, sampleId, sampleCode, sampleName);
        return R.ok();
    }

    @DeleteMapping("/sample")
    public R<?> unlinkSample(@RequestParam Long productId, @RequestParam Long sampleId) {
        productService.unlinkSample(productId, sampleId);
        return R.ok();
    }

    @PostMapping("/mold")
    public R<?> linkMold(@RequestParam Long productId, @RequestParam Long moldId,
                         @RequestParam(required = false) String moldCode,
                         @RequestParam(required = false) String moldName) {
        productService.linkMold(productId, moldId, moldCode, moldName);
        return R.ok();
    }

    @DeleteMapping("/mold")
    public R<?> unlinkMold(@RequestParam Long productId, @RequestParam Long moldId) {
        productService.unlinkMold(productId, moldId);
        return R.ok();
    }
}