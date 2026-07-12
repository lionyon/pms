package com.pms.cost.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.cost.dto.CostCreateDTO;
import com.pms.cost.dto.CostQueryDTO;
import com.pms.cost.entity.*;
import com.pms.cost.mapper.*;
import com.pms.cost.service.CostService;
import com.pms.cost.vo.CostVO;
import com.pms.cost.vo.ProductCostVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CostServiceImpl implements CostService {

    private final MoldCostMapper moldCostMapper;
    private final PartCostMapper partCostMapper;
    private final OutsourceCostMapper outsourceCostMapper;
    private final ProductCostMapper productCostMapper;
    private final CostSnapshotMapper costSnapshotMapper;

    @Override
    public Page<CostVO> page(CostQueryDTO dto) {
        Page<CostVO> result = new Page<>(dto.getPageNum(), dto.getPageSize(), 0);
        List<CostVO> allRecords = new java.util.ArrayList<>();

        if ("MOLD".equals(dto.getCostType()) || dto.getCostType() == null) {
            LambdaQueryWrapper<MoldCost> wrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(dto.getCostPeriod())) {
                wrapper.eq(MoldCost::getCostPeriod, dto.getCostPeriod());
            }
            List<MoldCost> moldCosts = moldCostMapper.selectList(wrapper);
            allRecords.addAll(moldCosts.stream().map(c -> {
                CostVO vo = new CostVO();
                vo.setId(c.getId());
                vo.setCostType("MOLD");
                vo.setReferenceCode(c.getMoldCode());
                vo.setReferenceName(c.getMoldName());
                vo.setMaterialCost(c.getMaterialCost());
                vo.setProcessingCost(c.getProcessingCost());
                vo.setLaborCost(c.getLaborCost());
                vo.setTotalCost(c.getTotalCost());
                vo.setCostPeriod(c.getCostPeriod());
                vo.setCreateTime(c.getCreateTime());
                vo.setUpdateTime(c.getUpdateTime());
                return vo;
            }).collect(Collectors.toList()));
        }

        if ("PART".equals(dto.getCostType()) || dto.getCostType() == null) {
            LambdaQueryWrapper<PartCost> wrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(dto.getPartCode())) {
                wrapper.like(PartCost::getPartCode, dto.getPartCode());
            }
            List<PartCost> partCosts = partCostMapper.selectList(wrapper);
            allRecords.addAll(partCosts.stream().map(c -> {
                CostVO vo = new CostVO();
                vo.setId(c.getId());
                vo.setCostType("PART");
                vo.setReferenceCode(c.getPartCode());
                vo.setReferenceName(c.getPartName());
                vo.setMaterialCost(c.getMaterialCost());
                vo.setProcessingCost(c.getProcessingCost());
                vo.setTotalCost(c.getTotalCost());
                vo.setCostPeriod(c.getCostPeriod());
                vo.setCreateTime(c.getCreateTime());
                vo.setUpdateTime(c.getUpdateTime());
                return vo;
            }).collect(Collectors.toList()));
        }

        result.setRecords(allRecords);
        result.setTotal(allRecords.size());
        return result;
    }

    @Override
    public CostVO getById(Long id) {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CostVO create(CostCreateDTO dto) {
        if ("MOLD".equals(dto.getCostType())) {
            MoldCost cost = new MoldCost();
            cost.setMoldCode(dto.getMoldCode());
            cost.setMoldName(dto.getMoldName());
            cost.setMaterialCost(dto.getMaterialCost());
            cost.setProcessingCost(dto.getProcessingCost());
            cost.setLaborCost(dto.getLaborCost());
            cost.setTotalCost(calculateTotal(dto));
            cost.setCostPeriod(dto.getCostPeriod());
            cost.setRemark(dto.getRemark());
            moldCostMapper.insert(cost);
            log.info("创建模具成本: {}", cost.getMoldCode());
        } else if ("PART".equals(dto.getCostType())) {
            PartCost cost = new PartCost();
            cost.setPartCode(dto.getPartCode());
            cost.setPartName(dto.getPartName());
            cost.setMaterialCost(dto.getMaterialCost());
            cost.setProcessingCost(dto.getProcessingCost());
            cost.setTotalCost(calculateTotal(dto));
            cost.setCostPeriod(dto.getCostPeriod());
            cost.setRemark(dto.getRemark());
            partCostMapper.insert(cost);
            log.info("创建零件成本: {}", cost.getPartCode());
        }

        CostVO vo = new CostVO();
        BeanUtil.copyProperties(dto, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除成本记录: {}", id);
    }

    @Override
    public ProductCostVO getProductCost(String productCode) {
        ProductCost cost = productCostMapper.selectOne(
                new LambdaQueryWrapper<ProductCost>().eq(ProductCost::getProductCode, productCode));
        if (cost == null) return null;

        ProductCostVO vo = new ProductCostVO();
        BeanUtil.copyProperties(cost, vo);

        List<CostSnapshot> snapshots = costSnapshotMapper.selectList(
                new LambdaQueryWrapper<CostSnapshot>().eq(CostSnapshot::getProductCode, productCode)
                        .orderByDesc(CostSnapshot::getSnapshotDate));
        vo.setSnapshots(snapshots);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void takeSnapshot(String productCode) {
        ProductCost cost = productCostMapper.selectOne(
                new LambdaQueryWrapper<ProductCost>().eq(ProductCost::getProductCode, productCode));
        if (cost == null) {
            throw new RuntimeException("产品成本记录不存在");
        }

        CostSnapshot snapshot = new CostSnapshot();
        snapshot.setProductCode(cost.getProductCode());
        snapshot.setProductName(cost.getProductName());
        snapshot.setTotalCost(cost.getTotalCost());
        snapshot.setSnapshotDate(LocalDate.now());
        snapshot.setSnapshotType("AUTO");
        costSnapshotMapper.insert(snapshot);

        log.info("创建成本快照: {} -> {}", productCode, cost.getTotalCost());
    }

    @Override
    public Page<ProductCostVO> pageProductCost(Integer pageNum, Integer pageSize, String productCode) {
        LambdaQueryWrapper<ProductCost> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(productCode)) {
            wrapper.like(ProductCost::getProductCode, productCode);
        }
        wrapper.orderByDesc(ProductCost::getCreateTime);
        Page<ProductCost> page = productCostMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        Page<ProductCostVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(c -> {
            ProductCostVO vo = new ProductCostVO();
            BeanUtil.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList()));
        return result;
    }

    private BigDecimal calculateTotal(CostCreateDTO dto) {
        BigDecimal total = BigDecimal.ZERO;
        if (dto.getMaterialCost() != null) total = total.add(dto.getMaterialCost());
        if (dto.getLaborCost() != null) total = total.add(dto.getLaborCost());
        if (dto.getManufacturingCost() != null) total = total.add(dto.getManufacturingCost());
        if (dto.getProcessingCost() != null) total = total.add(dto.getProcessingCost());
        return total;
    }
}