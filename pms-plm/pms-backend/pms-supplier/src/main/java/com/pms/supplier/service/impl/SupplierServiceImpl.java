package com.pms.supplier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.supplier.dto.*;
import com.pms.supplier.entity.*;
import com.pms.supplier.mapper.*;
import com.pms.supplier.service.SupplierService;
import com.pms.supplier.vo.SupplierVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    private final SupplierMapper supplierMapper;
    private final SupplierContactMapper supplierContactMapper;
    private final SupplierEvaluationMapper supplierEvaluationMapper;

    @Override
    public Page<SupplierVO> page(SupplierQueryDTO dto) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getSupplierCode())) {
            wrapper.like(Supplier::getSupplierCode, dto.getSupplierCode());
        }
        if (StringUtils.hasText(dto.getSupplierName())) {
            wrapper.like(Supplier::getSupplierName, dto.getSupplierName());
        }
        if (StringUtils.hasText(dto.getSupplierType())) {
            wrapper.eq(Supplier::getSupplierType, dto.getSupplierType());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(Supplier::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(Supplier::getScore);

        Page<Supplier> page = supplierMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        Page<SupplierVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<SupplierVO> vos = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        result.setRecords(vos);
        return result;
    }

    @Override
    public SupplierVO getById(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            return null;
        }
        return toVO(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierVO create(SupplierCreateDTO dto) {
        Supplier supplier = new Supplier();
        BeanUtil.copyProperties(dto, supplier);
        supplier.setStatus("ACTIVE");
        supplier.setScore(BigDecimal.ZERO);
        supplier.setRank(0);
        supplierMapper.insert(supplier);
        log.info("创建供应商: {}", supplier.getSupplierName());
        return toVO(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierVO update(SupplierCreateDTO dto) {
        Supplier supplier = supplierMapper.selectById(dto.getSupplierCode());
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }
        BeanUtil.copyProperties(dto, supplier);
        supplierMapper.updateById(supplier);
        log.info("更新供应商: {}", supplier.getSupplierName());
        return toVO(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }
        supplierMapper.deleteById(id);
        log.info("删除供应商: {}", supplier.getSupplierName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluate(EvaluationDTO dto) {
        Supplier supplier = supplierMapper.selectById(dto.getSupplierId());
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }

        SupplierEvaluation evaluation = new SupplierEvaluation();
        BeanUtil.copyProperties(dto, evaluation);
        evaluation.setEvaluationCode("EVAL-" + System.currentTimeMillis());
        evaluation.setEvaluationDate(LocalDate.now());

        // Calculate total score (average of all dimensions)
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        if (dto.getQualityScore() != null) { total = total.add(dto.getQualityScore()); count++; }
        if (dto.getDeliveryScore() != null) { total = total.add(dto.getDeliveryScore()); count++; }
        if (dto.getServiceScore() != null) { total = total.add(dto.getServiceScore()); count++; }
        if (dto.getPriceScore() != null) { total = total.add(dto.getPriceScore()); count++; }
        if (count > 0) {
            evaluation.setTotalScore(total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
        }
        supplierEvaluationMapper.insert(evaluation);

        // Update supplier average score
        List<SupplierEvaluation> evaluations = supplierEvaluationMapper.selectList(
                new LambdaQueryWrapper<SupplierEvaluation>()
                        .eq(SupplierEvaluation::getSupplierId, supplier.getId()));
        BigDecimal avgScore = evaluations.stream()
                .map(SupplierEvaluation::getTotalScore)
                .filter(s -> s != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(evaluations.size(), 1)), 2, RoundingMode.HALF_UP);
        supplier.setScore(avgScore);
        supplierMapper.updateById(supplier);

        log.info("供应商评估完成: {} -> score: {}", supplier.getSupplierName(), avgScore);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRank(Long supplierId, Integer rank) {
        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }
        supplier.setRank(rank);
        supplierMapper.updateById(supplier);
        log.info("更新供应商排名: {} -> rank: {}", supplier.getSupplierName(), rank);
    }

    private SupplierVO toVO(Supplier supplier) {
        SupplierVO vo = new SupplierVO();
        BeanUtil.copyProperties(supplier, vo);

        List<SupplierContact> contacts = supplierContactMapper.selectList(
                new LambdaQueryWrapper<SupplierContact>().eq(SupplierContact::getSupplierId, supplier.getId()));
        vo.setContacts(contacts);

        List<SupplierEvaluation> evaluations = supplierEvaluationMapper.selectList(
                new LambdaQueryWrapper<SupplierEvaluation>().eq(SupplierEvaluation::getSupplierId, supplier.getId())
                        .orderByDesc(SupplierEvaluation::getEvaluationDate));
        vo.setEvaluations(evaluations);

        return vo;
    }
}