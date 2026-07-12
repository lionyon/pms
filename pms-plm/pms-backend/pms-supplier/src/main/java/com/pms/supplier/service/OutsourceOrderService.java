package com.pms.supplier.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.supplier.dto.AcceptanceDTO;
import com.pms.supplier.dto.OutsourceOrderCreateDTO;
import com.pms.supplier.dto.OutsourceOrderQueryDTO;
import com.pms.supplier.vo.OutsourceOrderVO;

public interface OutsourceOrderService {

    Page<OutsourceOrderVO> page(OutsourceOrderQueryDTO dto);

    OutsourceOrderVO getById(Long id);

    OutsourceOrderVO create(OutsourceOrderCreateDTO dto);

    void delete(Long id);

    void updateProgress(Long orderId, Integer progress);

    void accept(AcceptanceDTO dto);

    void updateStatus(Long orderId, String status);
}