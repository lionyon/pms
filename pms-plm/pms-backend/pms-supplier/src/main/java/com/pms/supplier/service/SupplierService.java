package com.pms.supplier.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.supplier.dto.*;
import com.pms.supplier.vo.SupplierVO;

public interface SupplierService {

    Page<SupplierVO> page(SupplierQueryDTO dto);

    SupplierVO getById(Long id);

    SupplierVO create(SupplierCreateDTO dto);

    SupplierVO update(SupplierCreateDTO dto);

    void delete(Long id);

    void evaluate(EvaluationDTO dto);

    void updateRank(Long supplierId, Integer rank);
}