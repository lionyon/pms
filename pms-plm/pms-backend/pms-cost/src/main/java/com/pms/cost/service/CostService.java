package com.pms.cost.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.CostCreateDTO;
import com.pms.cost.dto.CostQueryDTO;
import com.pms.cost.vo.CostVO;
import com.pms.cost.vo.ProductCostVO;

public interface CostService {

    Page<CostVO> page(CostQueryDTO dto);

    CostVO getById(Long id);

    CostVO create(CostCreateDTO dto);

    void delete(Long id);

    ProductCostVO getProductCost(String productCode);

    void takeSnapshot(String productCode);

    Page<ProductCostVO> pageProductCost(Integer pageNum, Integer pageSize, String productCode);
}