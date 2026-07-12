package com.pms.sample.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.sample.dto.MergeRequestDTO;
import com.pms.sample.entity.SampleMerge;
import com.pms.sample.vo.SampleMergeVO;

public interface SampleMergeService extends IService<SampleMerge> {
    SampleMergeVO merge(MergeRequestDTO dto);
    SampleMergeVO preview(MergeRequestDTO dto);
    SampleMergeVO getById(Long id);
    void delete(Long id);
}