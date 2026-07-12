package com.pms.supplier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.supplier.dto.AcceptanceDTO;
import com.pms.supplier.dto.OutsourceOrderCreateDTO;
import com.pms.supplier.dto.OutsourceOrderQueryDTO;
import com.pms.supplier.entity.*;
import com.pms.supplier.mapper.*;
import com.pms.supplier.service.OutsourceOrderService;
import com.pms.supplier.vo.OutsourceOrderVO;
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
public class OutsourceOrderServiceImpl extends ServiceImpl<OutsourceOrderMapper, OutsourceOrder>
        implements OutsourceOrderService {

    private final OutsourceOrderMapper outsourceOrderMapper;
    private final OutsourceAcceptanceMapper outsourceAcceptanceMapper;
    private final OutsourceDeliveryTrackingMapper outsourceDeliveryTrackingMapper;
    private final SupplierMapper supplierMapper;

    @Override
    public Page<OutsourceOrderVO> page(OutsourceOrderQueryDTO dto) {
        LambdaQueryWrapper<OutsourceOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getOrderCode())) {
            wrapper.like(OutsourceOrder::getOrderCode, dto.getOrderCode());
        }
        if (dto.getSupplierId() != null) {
            wrapper.eq(OutsourceOrder::getSupplierId, dto.getSupplierId());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(OutsourceOrder::getStatus, dto.getStatus());
        }
        if (dto.getOrderDateStart() != null) {
            wrapper.ge(OutsourceOrder::getOrderDate, dto.getOrderDateStart());
        }
        if (dto.getOrderDateEnd() != null) {
            wrapper.le(OutsourceOrder::getOrderDate, dto.getOrderDateEnd());
        }
        wrapper.orderByDesc(OutsourceOrder::getCreateTime);

        Page<OutsourceOrder> page = outsourceOrderMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        Page<OutsourceOrderVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<OutsourceOrderVO> vos = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        result.setRecords(vos);
        return result;
    }

    @Override
    public OutsourceOrderVO getById(Long id) {
        OutsourceOrder order = outsourceOrderMapper.selectById(id);
        if (order == null) {
            return null;
        }
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutsourceOrderVO create(OutsourceOrderCreateDTO dto) {
        Supplier supplier = supplierMapper.selectById(dto.getSupplierId());
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }

        OutsourceOrder order = new OutsourceOrder();
        BeanUtil.copyProperties(dto, order);
        order.setOrderCode("OUT-" + System.currentTimeMillis());
        order.setSupplierName(supplier.getSupplierName());
        order.setStatus("PENDING");
        order.setProgress(0);
        order.setOrderDate(LocalDate.now());
        if (order.getTotalAmount() == null && order.getUnitPrice() != null) {
            order.setTotalAmount(order.getUnitPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        }
        outsourceOrderMapper.insert(order);

        log.info("创建外协订单: {}", order.getOrderCode());
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        OutsourceOrder order = outsourceOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("外协订单不存在");
        }
        outsourceOrderMapper.deleteById(id);
        log.info("删除外协订单: {}", order.getOrderCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long orderId, Integer progress) {
        OutsourceOrder order = outsourceOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("外协订单不存在");
        }
        if (progress < 0 || progress > 100) {
            throw new RuntimeException("进度必须在0-100之间");
        }
        order.setProgress(progress);
        if (progress >= 100) {
            order.setStatus("COMPLETED");
        }
        outsourceOrderMapper.updateById(order);
        log.info("更新外协订单进度: {} -> {}%", order.getOrderCode(), progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void accept(AcceptanceDTO dto) {
        OutsourceOrder order = outsourceOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new RuntimeException("外协订单不存在");
        }

        OutsourceAcceptance acceptance = new OutsourceAcceptance();
        BeanUtil.copyProperties(dto, acceptance);
        acceptance.setAcceptanceCode("ACP-" + System.currentTimeMillis());
        acceptance.setAcceptanceDate(LocalDate.now());

        if (acceptance.getAcceptanceQuantity() != null && acceptance.getAcceptanceQuantity() > 0) {
            BigDecimal rate = BigDecimal.valueOf(acceptance.getQualifiedQuantity() != null ? acceptance.getQualifiedQuantity() : 0)
                    .divide(BigDecimal.valueOf(acceptance.getAcceptanceQuantity()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            acceptance.setAcceptanceRate(rate);
        }
        outsourceAcceptanceMapper.insert(acceptance);

        order.setStatus("ACCEPTED");
        order.setActualDeliveryDate(LocalDate.now());
        outsourceOrderMapper.updateById(order);

        log.info("外协订单验收完成: {} -> rate: {}%", order.getOrderCode(),
                acceptance.getAcceptanceRate());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long orderId, String status) {
        OutsourceOrder order = outsourceOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("外协订单不存在");
        }
        order.setStatus(status);
        outsourceOrderMapper.updateById(order);
        log.info("更新外协订单状态: {} -> {}", order.getOrderCode(), status);
    }

    private OutsourceOrderVO toVO(OutsourceOrder order) {
        OutsourceOrderVO vo = new OutsourceOrderVO();
        BeanUtil.copyProperties(order, vo);

        List<OutsourceAcceptance> acceptances = outsourceAcceptanceMapper.selectList(
                new LambdaQueryWrapper<OutsourceAcceptance>().eq(OutsourceAcceptance::getOrderId, order.getId())
                        .orderByDesc(OutsourceAcceptance::getCreateTime));
        vo.setAcceptances(acceptances);

        List<OutsourceDeliveryTracking> deliveries = outsourceDeliveryTrackingMapper.selectList(
                new LambdaQueryWrapper<OutsourceDeliveryTracking>().eq(OutsourceDeliveryTracking::getOrderId, order.getId())
                        .orderByDesc(OutsourceDeliveryTracking::getTrackingDate));
        vo.setDeliveries(deliveries);

        return vo;
    }
}