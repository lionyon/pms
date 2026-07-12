package com.pms.sample.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.sample.dto.MergeRequestDTO;
import com.pms.sample.entity.Sample;
import com.pms.sample.entity.SampleMerge;
import com.pms.sample.mapper.SampleMapper;
import com.pms.sample.mapper.SampleMergeMapper;
import com.pms.sample.service.SampleMergeService;
import com.pms.sample.vo.SampleMergeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SampleMergeServiceImpl extends ServiceImpl<SampleMergeMapper, SampleMerge> implements SampleMergeService {

    private final SampleMapper sampleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SampleMergeVO merge(MergeRequestDTO dto) {
        validateMerge(dto);
        SampleMerge merge = new SampleMerge();
        merge.setMergeCode("MG" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int)(Math.random() * 10000)));
        merge.setMergeName("样件合并_" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN));
        merge.setMergeType(dto.getMergeType() != null ? dto.getMergeType() : "STANDARD");
        merge.setSourceSampleIds(dto.getSourceSampleIds().stream().map(String::valueOf).collect(Collectors.joining(",")));
        List<Sample> sourceSamples = sampleMapper.selectBatchIds(dto.getSourceSampleIds());
        merge.setSourceSampleCodes(sourceSamples.stream().map(Sample::getSampleCode).collect(Collectors.joining(",")));
        Sample targetSample = sampleMapper.selectById(dto.getTargetSampleId());
        merge.setTargetSampleId(targetSample.getId());
        merge.setTargetSampleCode(targetSample.getSampleCode());
        merge.setSourceCount(dto.getSourceSampleIds().size());
        merge.setStatus("MERGED");
        merge.setRemark(dto.getRemark());
        save(merge);
        log.info("Merged samples: {} -> {}", merge.getSourceSampleCodes(), merge.getTargetSampleCode());
        return toVO(merge);
    }

    @Override
    public SampleMergeVO preview(MergeRequestDTO dto) {
        validateMerge(dto);
        SampleMerge merge = new SampleMerge();
        merge.setMergeType(dto.getMergeType() != null ? dto.getMergeType() : "STANDARD");
        merge.setSourceSampleIds(dto.getSourceSampleIds().stream().map(String::valueOf).collect(Collectors.joining(",")));
        List<Sample> sourceSamples = sampleMapper.selectBatchIds(dto.getSourceSampleIds());
        merge.setSourceSampleCodes(sourceSamples.stream().map(Sample::getSampleCode).collect(Collectors.joining(",")));
        Sample targetSample = sampleMapper.selectById(dto.getTargetSampleId());
        merge.setTargetSampleCode(targetSample.getSampleCode());
        merge.setSourceCount(dto.getSourceSampleIds().size());
        merge.setStatus("PREVIEW");
        return toVO(merge);
    }

    @Override
    public SampleMergeVO getById(Long id) {
        SampleMerge merge = super.getById(id);
        return merge == null ? null : toVO(merge);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("合并记录不存在");
        }
        removeById(id);
        log.info("Deleted merge: {}", id);
    }

    private void validateMerge(MergeRequestDTO dto) {
        if (dto.getSourceSampleIds() == null || dto.getSourceSampleIds().isEmpty()) {
            throw new BusinessException("源样件列表不能为空");
        }
        if (dto.getTargetSampleId() == null) {
            throw new BusinessException("目标样件不能为空");
        }
        if (dto.getSourceSampleIds().contains(dto.getTargetSampleId())) {
            throw new BusinessException("目标样件不能与源样件重复");
        }
        Sample target = sampleMapper.selectById(dto.getTargetSampleId());
        if (target == null) {
            throw new BusinessException("目标样件不存在");
        }
    }

    private SampleMergeVO toVO(SampleMerge merge) {
        SampleMergeVO vo = BeanUtil.copyProperties(merge, SampleMergeVO.class);
        if (merge.getSourceSampleCodes() != null) {
            vo.setSourceSampleCodes(Arrays.asList(merge.getSourceSampleCodes().split(",")));
        }
        return vo;
    }
}