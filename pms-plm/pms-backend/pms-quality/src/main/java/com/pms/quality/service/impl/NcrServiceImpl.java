package com.pms.quality.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.NcrCreateDTO;
import com.pms.quality.dto.NcrUpdateDTO;
import com.pms.quality.entity.Ncr;
import com.pms.quality.mapper.NcrMapper;
import com.pms.quality.service.NcrService;
import com.pms.quality.vo.NcrVO;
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
public class NcrServiceImpl implements NcrService {

    private final NcrMapper ncrMapper;

    @Override
    public Page<NcrVO> page(Integer pageNum, Integer pageSize, String ncrCode, String status) {
        LambdaQueryWrapper<Ncr> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(ncrCode)) {
            wrapper.like(Ncr::getNcrCode, ncrCode);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Ncr::getStatus, status);
        }
        wrapper.orderByDesc(Ncr::getCreateTime);
        Page<Ncr> page = ncrMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<NcrVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public NcrVO getById(Long id) {
        Ncr ncr = ncrMapper.selectById(id);
        if (ncr == null) return null;
        return toVO(ncr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NcrVO create(NcrCreateDTO dto) {
        Ncr ncr = new Ncr();
        BeanUtil.copyProperties(dto, ncr);
        ncr.setNcrCode("NCR-" + System.currentTimeMillis());
        ncr.setStatus("OPEN");
        ncr.setCreateDate(LocalDate.now());
        ncrMapper.insert(ncr);
        log.info("创建NCR: {}", ncr.getNcrCode());
        return toVO(ncr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NcrVO update(NcrUpdateDTO dto) {
        Ncr ncr = ncrMapper.selectById(dto.getId());
        if (ncr == null) {
            throw new RuntimeException("NCR不存在");
        }
        BeanUtil.copyProperties(dto, ncr);
        ncrMapper.updateById(ncr);
        log.info("更新NCR: {}", ncr.getNcrCode());
        return toVO(ncr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Ncr ncr = ncrMapper.selectById(id);
        if (ncr == null) {
            throw new RuntimeException("NCR不存在");
        }
        ncrMapper.deleteById(id);
        log.info("删除NCR: {}", ncr.getNcrCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(Long ncrId, String handler, String disposition) {
        Ncr ncr = ncrMapper.selectById(ncrId);
        if (ncr == null) {
            throw new RuntimeException("NCR不存在");
        }
        if (!"OPEN".equals(ncr.getStatus())) {
            throw new RuntimeException("只有OPEN状态的NCR可以处理");
        }
        ncr.setHandler(handler);
        ncr.setDisposition(disposition);
        ncr.setStatus("PROCESSING");
        ncrMapper.updateById(ncr);
        log.info("处理NCR: {} -> {}", ncr.getNcrCode(), disposition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long ncrId) {
        Ncr ncr = ncrMapper.selectById(ncrId);
        if (ncr == null) {
            throw new RuntimeException("NCR不存在");
        }
        if (!"PROCESSING".equals(ncr.getStatus())) {
            throw new RuntimeException("只有PROCESSING状态的NCR可以关闭");
        }
        ncr.setStatus("CLOSED");
        ncr.setCloseDate(LocalDate.now());
        ncrMapper.updateById(ncr);
        log.info("关闭NCR: {}", ncr.getNcrCode());
    }

    private NcrVO toVO(Ncr ncr) {
        NcrVO vo = new NcrVO();
        BeanUtil.copyProperties(ncr, vo);
        return vo;
    }
}