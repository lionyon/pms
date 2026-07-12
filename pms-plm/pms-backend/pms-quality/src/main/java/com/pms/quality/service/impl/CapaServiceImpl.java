package com.pms.quality.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.CapaCreateDTO;
import com.pms.quality.dto.CapaUpdateDTO;
import com.pms.quality.entity.Capa;
import com.pms.quality.entity.Ncr;
import com.pms.quality.mapper.CapaMapper;
import com.pms.quality.mapper.NcrMapper;
import com.pms.quality.service.CapaService;
import com.pms.quality.vo.CapaVO;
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
public class CapaServiceImpl implements CapaService {

    private final CapaMapper capaMapper;
    private final NcrMapper ncrMapper;

    @Override
    public Page<CapaVO> page(Integer pageNum, Integer pageSize, String capaCode, String status) {
        LambdaQueryWrapper<Capa> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(capaCode)) {
            wrapper.like(Capa::getCapaCode, capaCode);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Capa::getStatus, status);
        }
        wrapper.orderByDesc(Capa::getCreateTime);
        Page<Capa> page = capaMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<CapaVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public CapaVO getById(Long id) {
        Capa capa = capaMapper.selectById(id);
        if (capa == null) return null;
        return toVO(capa);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CapaVO create(CapaCreateDTO dto) {
        Capa capa = new Capa();
        BeanUtil.copyProperties(dto, capa);
        capa.setCapaCode("CAPA-" + System.currentTimeMillis());
        capa.setStatus("OPEN");

        if (dto.getNcrId() != null) {
            Ncr ncr = ncrMapper.selectById(dto.getNcrId());
            if (ncr != null) {
                capa.setNcrCode(ncr.getNcrCode());
            }
        }

        capaMapper.insert(capa);
        log.info("创建CAPA: {}", capa.getCapaCode());
        return toVO(capa);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CapaVO update(CapaUpdateDTO dto) {
        Capa capa = capaMapper.selectById(dto.getId());
        if (capa == null) {
            throw new RuntimeException("CAPA不存在");
        }
        BeanUtil.copyProperties(dto, capa);
        capaMapper.updateById(capa);
        log.info("更新CAPA: {}", capa.getCapaCode());
        return toVO(capa);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Capa capa = capaMapper.selectById(id);
        if (capa == null) {
            throw new RuntimeException("CAPA不存在");
        }
        capaMapper.deleteById(id);
        log.info("删除CAPA: {}", capa.getCapaCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verify(Long capaId, String verificationResult, String verifier) {
        Capa capa = capaMapper.selectById(capaId);
        if (capa == null) {
            throw new RuntimeException("CAPA不存在");
        }
        capa.setVerificationResult(verificationResult);
        capa.setVerifier(verifier);
        capa.setVerificationDate(LocalDate.now());
        capa.setStatus("VERIFIED");
        capaMapper.updateById(capa);
        log.info("CAPA验证完成: {} -> {}", capa.getCapaCode(), verificationResult);
    }

    private CapaVO toVO(Capa capa) {
        CapaVO vo = new CapaVO();
        BeanUtil.copyProperties(capa, vo);
        return vo;
    }
}