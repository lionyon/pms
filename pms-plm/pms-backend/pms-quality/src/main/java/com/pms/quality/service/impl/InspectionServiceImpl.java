package com.pms.quality.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.InspectionCreateDTO;
import com.pms.quality.dto.InspectionDetailDTO;
import com.pms.quality.dto.InspectionQueryDTO;
import com.pms.quality.entity.*;
import com.pms.quality.mapper.*;
import com.pms.quality.service.InspectionService;
import com.pms.quality.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {

    private final IncomingInspectionMapper incomingInspectionMapper;
    private final IncomingInspectionDetailMapper incomingInspectionDetailMapper;
    private final TrialInspectionMapper trialInspectionMapper;
    private final TrialInspectionDetailMapper trialInspectionDetailMapper;
    private final AssemblyInspectionMapper assemblyInspectionMapper;
    private final AssemblyInspectionDetailMapper assemblyInspectionDetailMapper;
    private final OutgoingInspectionMapper outgoingInspectionMapper;

    @Override
    public Page<IncomingInspectionVO> pageIncoming(InspectionQueryDTO dto) {
        LambdaQueryWrapper<IncomingInspection> wrapper = buildIncomingWrapper(dto);
        Page<IncomingInspection> page = incomingInspectionMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return convertIncomingPage(page);
    }

    @Override
    public IncomingInspectionVO getIncomingById(Long id) {
        IncomingInspection inspection = incomingInspectionMapper.selectById(id);
        if (inspection == null) return null;
        return toIncomingVO(inspection);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IncomingInspectionVO createIncoming(InspectionCreateDTO dto) {
        IncomingInspection inspection = new IncomingInspection();
        BeanUtil.copyProperties(dto, inspection);
        inspection.setInspectionCode("INC-" + System.currentTimeMillis());
        inspection.setInspectionDate(LocalDate.now());
        incomingInspectionMapper.insert(inspection);

        saveIncomingDetails(inspection.getId(), dto.getDetails());
        updateIncomingResult(inspection, dto.getDetails());

        log.info("创建来料检验: {}", inspection.getInspectionCode());
        return toIncomingVO(inspection);
    }

    @Override
    public Page<TrialInspectionVO> pageTrial(InspectionQueryDTO dto) {
        LambdaQueryWrapper<TrialInspection> wrapper = buildTrialWrapper(dto);
        Page<TrialInspection> page = trialInspectionMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return convertTrialPage(page);
    }

    @Override
    public TrialInspectionVO getTrialById(Long id) {
        TrialInspection inspection = trialInspectionMapper.selectById(id);
        if (inspection == null) return null;
        return toTrialVO(inspection);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrialInspectionVO createTrial(InspectionCreateDTO dto) {
        TrialInspection inspection = new TrialInspection();
        BeanUtil.copyProperties(dto, inspection);
        inspection.setInspectionCode("TRL-" + System.currentTimeMillis());
        inspection.setInspectionDate(LocalDate.now());
        trialInspectionMapper.insert(inspection);

        saveTrialDetails(inspection.getId(), dto.getDetails());
        updateTrialResult(inspection, dto.getDetails());

        log.info("创建试模检验: {}", inspection.getInspectionCode());
        return toTrialVO(inspection);
    }

    @Override
    public Page<AssemblyInspectionVO> pageAssembly(InspectionQueryDTO dto) {
        LambdaQueryWrapper<AssemblyInspection> wrapper = buildAssemblyWrapper(dto);
        Page<AssemblyInspection> page = assemblyInspectionMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return convertAssemblyPage(page);
    }

    @Override
    public AssemblyInspectionVO getAssemblyById(Long id) {
        AssemblyInspection inspection = assemblyInspectionMapper.selectById(id);
        if (inspection == null) return null;
        return toAssemblyVO(inspection);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssemblyInspectionVO createAssembly(InspectionCreateDTO dto) {
        AssemblyInspection inspection = new AssemblyInspection();
        BeanUtil.copyProperties(dto, inspection);
        inspection.setInspectionCode("ASM-" + System.currentTimeMillis());
        inspection.setInspectionDate(LocalDate.now());
        assemblyInspectionMapper.insert(inspection);

        saveAssemblyDetails(inspection.getId(), dto.getDetails());
        updateAssemblyResult(inspection, dto.getDetails());

        log.info("创建试装检验: {}", inspection.getInspectionCode());
        return toAssemblyVO(inspection);
    }

    @Override
    public Page<OutgoingInspectionVO> pageOutgoing(InspectionQueryDTO dto) {
        LambdaQueryWrapper<OutgoingInspection> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getInspectionCode())) {
            wrapper.like(OutgoingInspection::getInspectionCode, dto.getInspectionCode());
        }
        if (StringUtils.hasText(dto.getInspectionResult())) {
            wrapper.eq(OutgoingInspection::getInspectionResult, dto.getInspectionResult());
        }
        wrapper.orderByDesc(OutgoingInspection::getCreateTime);
        Page<OutgoingInspection> page = outgoingInspectionMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        Page<OutgoingInspectionVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toOutgoingVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public OutgoingInspectionVO getOutgoingById(Long id) {
        OutgoingInspection inspection = outgoingInspectionMapper.selectById(id);
        if (inspection == null) return null;
        return toOutgoingVO(inspection);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutgoingInspectionVO createOutgoing(InspectionCreateDTO dto) {
        OutgoingInspection inspection = new OutgoingInspection();
        BeanUtil.copyProperties(dto, inspection);
        inspection.setInspectionCode("OUT-" + System.currentTimeMillis());
        inspection.setInspectionDate(LocalDate.now());
        outgoingInspectionMapper.insert(inspection);

        log.info("创建出货检验: {}", inspection.getInspectionCode());
        return toOutgoingVO(inspection);
    }

    private LambdaQueryWrapper<IncomingInspection> buildIncomingWrapper(InspectionQueryDTO dto) {
        LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getInspectionCode())) {
            wrapper.like(IncomingInspection::getInspectionCode, dto.getInspectionCode());
        }
        if (StringUtils.hasText(dto.getPartCode())) {
            wrapper.like(IncomingInspection::getPartCode, dto.getPartCode());
        }
        if (StringUtils.hasText(dto.getInspectionResult())) {
            wrapper.eq(IncomingInspection::getInspectionResult, dto.getInspectionResult());
        }
        wrapper.orderByDesc(IncomingInspection::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<TrialInspection> buildTrialWrapper(InspectionQueryDTO dto) {
        LambdaQueryWrapper<TrialInspection> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getInspectionCode())) {
            wrapper.like(TrialInspection::getInspectionCode, dto.getInspectionCode());
        }
        if (StringUtils.hasText(dto.getPartCode())) {
            wrapper.like(TrialInspection::getPartCode, dto.getPartCode());
        }
        if (StringUtils.hasText(dto.getInspectionResult())) {
            wrapper.eq(TrialInspection::getInspectionResult, dto.getInspectionResult());
        }
        wrapper.orderByDesc(TrialInspection::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<AssemblyInspection> buildAssemblyWrapper(InspectionQueryDTO dto) {
        LambdaQueryWrapper<AssemblyInspection> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getInspectionCode())) {
            wrapper.like(AssemblyInspection::getInspectionCode, dto.getInspectionCode());
        }
        if (StringUtils.hasText(dto.getInspectionResult())) {
            wrapper.eq(AssemblyInspection::getInspectionResult, dto.getInspectionResult());
        }
        wrapper.orderByDesc(AssemblyInspection::getCreateTime);
        return wrapper;
    }

    private void saveIncomingDetails(Long inspectionId, List<InspectionDetailDTO> dtos) {
        if (dtos == null) return;
        for (InspectionDetailDTO dto : dtos) {
            IncomingInspectionDetail detail = new IncomingInspectionDetail();
            detail.setInspectionId(inspectionId);
            BeanUtil.copyProperties(dto, detail);
            incomingInspectionDetailMapper.insert(detail);
        }
    }

    private void saveTrialDetails(Long inspectionId, List<InspectionDetailDTO> dtos) {
        if (dtos == null) return;
        for (InspectionDetailDTO dto : dtos) {
            TrialInspectionDetail detail = new TrialInspectionDetail();
            detail.setInspectionId(inspectionId);
            BeanUtil.copyProperties(dto, detail);
            trialInspectionDetailMapper.insert(detail);
        }
    }

    private void saveAssemblyDetails(Long inspectionId, List<InspectionDetailDTO> dtos) {
        if (dtos == null) return;
        for (InspectionDetailDTO dto : dtos) {
            AssemblyInspectionDetail detail = new AssemblyInspectionDetail();
            detail.setInspectionId(inspectionId);
            BeanUtil.copyProperties(dto, detail);
            assemblyInspectionDetailMapper.insert(detail);
        }
    }

    private void updateIncomingResult(IncomingInspection inspection, List<InspectionDetailDTO> details) {
        if (details == null || details.isEmpty()) return;
        long failCount = details.stream().filter(d -> "FAIL".equals(d.getResult())).count();
        if (failCount > 0) {
            inspection.setInspectionResult("FAIL");
            inspection.setDefectiveQuantity((int) failCount);
        } else {
            inspection.setInspectionResult("PASS");
        }
        inspection.setQualifiedQuantity(inspection.getSampleQuantity() != null ? inspection.getSampleQuantity() - (int) failCount : 0);
        incomingInspectionMapper.updateById(inspection);
    }

    private void updateTrialResult(TrialInspection inspection, List<InspectionDetailDTO> details) {
        if (details == null || details.isEmpty()) return;
        long failCount = details.stream().filter(d -> "FAIL".equals(d.getResult())).count();
        inspection.setInspectionResult(failCount > 0 ? "FAIL" : "PASS");
        inspection.setDefectiveQuantity((int) failCount);
        inspection.setQualifiedQuantity(inspection.getSampleQuantity() != null ? inspection.getSampleQuantity() - (int) failCount : 0);
        trialInspectionMapper.updateById(inspection);
    }

    private void updateAssemblyResult(AssemblyInspection inspection, List<InspectionDetailDTO> details) {
        if (details == null || details.isEmpty()) return;
        long failCount = details.stream().filter(d -> "FAIL".equals(d.getResult())).count();
        inspection.setInspectionResult(failCount > 0 ? "FAIL" : "PASS");
        inspection.setDefectiveQuantity((int) failCount);
        inspection.setQualifiedQuantity(inspection.getSampleQuantity() != null ? inspection.getSampleQuantity() - (int) failCount : 0);
        assemblyInspectionMapper.updateById(inspection);
    }

    private IncomingInspectionVO toIncomingVO(IncomingInspection inspection) {
        IncomingInspectionVO vo = new IncomingInspectionVO();
        BeanUtil.copyProperties(inspection, vo);
        List<IncomingInspectionDetail> details = incomingInspectionDetailMapper.selectList(
                new LambdaQueryWrapper<IncomingInspectionDetail>().eq(IncomingInspectionDetail::getInspectionId, inspection.getId()));
        vo.setDetails(details);
        return vo;
    }

    private TrialInspectionVO toTrialVO(TrialInspection inspection) {
        TrialInspectionVO vo = new TrialInspectionVO();
        BeanUtil.copyProperties(inspection, vo);
        List<TrialInspectionDetail> details = trialInspectionDetailMapper.selectList(
                new LambdaQueryWrapper<TrialInspectionDetail>().eq(TrialInspectionDetail::getInspectionId, inspection.getId()));
        vo.setDetails(details);
        return vo;
    }

    private AssemblyInspectionVO toAssemblyVO(AssemblyInspection inspection) {
        AssemblyInspectionVO vo = new AssemblyInspectionVO();
        BeanUtil.copyProperties(inspection, vo);
        List<AssemblyInspectionDetail> details = assemblyInspectionDetailMapper.selectList(
                new LambdaQueryWrapper<AssemblyInspectionDetail>().eq(AssemblyInspectionDetail::getInspectionId, inspection.getId()));
        vo.setDetails(details);
        return vo;
    }

    private OutgoingInspectionVO toOutgoingVO(OutgoingInspection inspection) {
        OutgoingInspectionVO vo = new OutgoingInspectionVO();
        BeanUtil.copyProperties(inspection, vo);
        return vo;
    }

    private Page<IncomingInspectionVO> convertIncomingPage(Page<IncomingInspection> page) {
        Page<IncomingInspectionVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toIncomingVO).collect(Collectors.toList()));
        return result;
    }

    private Page<TrialInspectionVO> convertTrialPage(Page<TrialInspection> page) {
        Page<TrialInspectionVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toTrialVO).collect(Collectors.toList()));
        return result;
    }

    private Page<AssemblyInspectionVO> convertAssemblyPage(Page<AssemblyInspection> page) {
        Page<AssemblyInspectionVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toAssemblyVO).collect(Collectors.toList()));
        return result;
    }
}