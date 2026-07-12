package com.pms.quality.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.CapaCreateDTO;
import com.pms.quality.dto.CapaUpdateDTO;
import com.pms.quality.vo.CapaVO;

public interface CapaService {

    Page<CapaVO> page(Integer pageNum, Integer pageSize, String capaCode, String status);

    CapaVO getById(Long id);

    CapaVO create(CapaCreateDTO dto);

    CapaVO update(CapaUpdateDTO dto);

    void delete(Long id);

    void verify(Long capaId, String verificationResult, String verifier);
}