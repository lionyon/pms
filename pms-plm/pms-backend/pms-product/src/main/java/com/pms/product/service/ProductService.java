package com.pms.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.product.dto.ProductCreateDTO;
import com.pms.product.dto.ProductQueryDTO;
import com.pms.product.dto.ProductUpdateDTO;
import com.pms.product.entity.Product;
import com.pms.product.vo.ProductVO;

import java.util.List;

public interface ProductService extends IService<Product> {
    ProductVO create(ProductCreateDTO dto);
    ProductVO update(ProductUpdateDTO dto);
    void delete(Long id);
    ProductVO getById(Long id);
    List<ProductVO> list(ProductQueryDTO dto);
    void linkSample(Long productId, Long sampleId, String sampleCode, String sampleName);
    void unlinkSample(Long productId, Long sampleId);
    void linkMold(Long productId, Long moldId, String moldCode, String moldName);
    void unlinkMold(Long productId, Long moldId);
}