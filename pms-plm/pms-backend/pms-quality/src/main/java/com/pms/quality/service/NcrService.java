package com.pms.quality.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.NcrCreateDTO;
import com.pms.quality.dto.NcrUpdateDTO;
import com.pms.quality.vo.NcrVO;

public interface NcrService {

    Page<NcrVO> page(Integer pageNum, Integer pageSize, String ncrCode, String status);

    NcrVO getById(Long id);

    NcrVO create(NcrCreateDTO dto);

    NcrVO update(NcrUpdateDTO dto);

    void delete(Long id);

    void process(Long ncrId, String handler, String disposition);

    void close(Long ncrId);
}