package com.pms.mold.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.mold.dto.*;
import com.pms.mold.entity.*;
import com.pms.mold.mapper.*;
import com.pms.mold.service.MoldService;
import com.pms.mold.vo.MoldVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MoldServiceImpl extends ServiceImpl<MoldMapper, Mold> implements MoldService {

    private final MoldMapper moldMapper;
    private final MoldProjectMapper moldProjectMapper;
    private final MoldProductMapper moldProductMapper;
    private final MoldPartMapper moldPartMapper;
    private final MoldMaintenanceMapper moldMaintenanceMapper;
    private final MoldTrialMapper moldTrialMapper;
    private final MoldLifecycleLogMapper moldLifecycleLogMapper;
    private final MoldSparePartMapper moldSparePartMapper;

    @Override
    public Page<MoldVO> page(MoldQueryDTO dto) {
        LambdaQueryWrapper<Mold> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getMoldCode())) {
            wrapper.like(Mold::getMoldCode, dto.getMoldCode());
        }
        if (StringUtils.hasText(dto.getMoldName())) {
            wrapper.like(Mold::getMoldName, dto.getMoldName());
        }
        if (StringUtils.hasText(dto.getMoldType())) {
            wrapper.eq(Mold::getMoldType, dto.getMoldType());
        }
        if (StringUtils.hasText(dto.getLifecycleStatus())) {
            wrapper.eq(Mold::getLifecycleStatus, dto.getLifecycleStatus());
        }
        if (dto.getLifecycleStage() != null) {
            wrapper.eq(Mold::getLifecycleStage, dto.getLifecycleStage());
        }
        if (StringUtils.hasText(dto.getManufacturer())) {
            wrapper.like(Mold::getManufacturer, dto.getManufacturer());
        }
        if (dto.getManufactureDateStart() != null) {
            wrapper.ge(Mold::getManufactureDate, dto.getManufactureDateStart());
        }
        if (dto.getManufactureDateEnd() != null) {
            wrapper.le(Mold::getManufactureDate, dto.getManufactureDateEnd());
        }
        wrapper.orderByDesc(Mold::getCreateTime);

        Page<Mold> page = moldMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        Page<MoldVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<MoldVO> vos = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        result.setRecords(vos);
        return result;
    }

    @Override
    public MoldVO getById(Long id) {
        Mold mold = moldMapper.selectById(id);
        if (mold == null) {
            return null;
        }
        return toVO(mold);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MoldVO create(MoldCreateDTO dto) {
        Mold mold = new Mold();
        BeanUtil.copyProperties(dto, mold);
        mold.setLifecycleStage(1);
        mold.setLifecycleStatus("DESIGN");
        mold.setCurrentShotCount(0);
        moldMapper.insert(mold);
        log.info("创建模具成功: {}", mold.getMoldCode());
        return toVO(mold);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MoldVO update(MoldUpdateDTO dto) {
        Mold mold = moldMapper.selectById(dto.getId());
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }
        BeanUtil.copyProperties(dto, mold);
        moldMapper.updateById(mold);
        log.info("更新模具成功: {}", mold.getMoldCode());
        return toVO(mold);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Mold mold = moldMapper.selectById(id);
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }
        moldMapper.deleteById(id);
        log.info("删除模具成功: {}", mold.getMoldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lifecycleTransition(MoldLifecycleDTO dto) {
        Mold mold = moldMapper.selectById(dto.getMoldId());
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }

        // Lifecycle: 1-DESIGN, 2-MANUFACTURE, 3-TRIAL, 4-PRODUCTION, 5-MAINTENANCE, 6-SCRAP, 7-ARCHIVE
        if (dto.getToStage() < 1 || dto.getToStage() > 7) {
            throw new RuntimeException("无效的生命周期阶段");
        }

        MoldLifecycleLog log = new MoldLifecycleLog();
        log.setMoldId(mold.getId());
        log.setFromStage(mold.getLifecycleStage());
        log.setToStage(dto.getToStage());
        log.setFromStatus(mold.getLifecycleStatus());
        log.setToStatus(dto.getToStatus());
        log.setOperator(dto.getOperator());
        log.setRemark(dto.getRemark());
        moldLifecycleLogMapper.insert(log);

        mold.setLifecycleStage(dto.getToStage());
        mold.setLifecycleStatus(dto.getToStatus());
        if (dto.getToStage() == 6) {
            mold.setScrapDate(java.time.LocalDate.now());
        }
        moldMapper.updateById(mold);

        log.info("模具生命周期流转: {} -> {} (阶段: {} -> {})",
                mold.getMoldCode(), dto.getToStatus(), mold.getLifecycleStage(), dto.getToStage());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMaintenance(MoldMaintenanceDTO dto) {
        Mold mold = moldMapper.selectById(dto.getMoldId());
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }

        MoldMaintenance maintenance = new MoldMaintenance();
        BeanUtil.copyProperties(dto, maintenance);
        maintenance.setStatus("PENDING");
        moldMaintenanceMapper.insert(maintenance);
        log.info("添加模具维修记录: {}", mold.getMoldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTrial(MoldTrialDTO dto) {
        Mold mold = moldMapper.selectById(dto.getMoldId());
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }

        MoldTrial trial = new MoldTrial();
        BeanUtil.copyProperties(dto, trial);
        moldTrialMapper.insert(trial);

        if (dto.getShotCount() != null && dto.getShotCount() > 0) {
            mold.setCurrentShotCount(mold.getCurrentShotCount() + dto.getShotCount());
            moldMapper.updateById(mold);
        }
        log.info("添加试模记录: {}", mold.getMoldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeMaintenance(Long maintenanceId) {
        MoldMaintenance maintenance = moldMaintenanceMapper.selectById(maintenanceId);
        if (maintenance == null) {
            throw new RuntimeException("维修记录不存在");
        }
        maintenance.setStatus("COMPLETED");
        maintenance.setActualDate(java.time.LocalDate.now());
        moldMaintenanceMapper.updateById(maintenance);
        log.info("完成维修: {}", maintenanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateShotCount(Long moldId, Integer shotCount) {
        Mold mold = moldMapper.selectById(moldId);
        if (mold == null) {
            throw new RuntimeException("模具不存在");
        }
        mold.setCurrentShotCount(shotCount);
        moldMapper.updateById(mold);
        log.info("更新模具射数: {} -> {}", mold.getMoldCode(), shotCount);
    }

    private MoldVO toVO(Mold mold) {
        MoldVO vo = new MoldVO();
        BeanUtil.copyProperties(mold, vo);

        // Load associations
        List<MoldProject> projects = moldProjectMapper.selectList(
                new LambdaQueryWrapper<MoldProject>().eq(MoldProject::getMoldId, mold.getId()));
        vo.setProjects(projects);

        List<MoldProduct> products = moldProductMapper.selectList(
                new LambdaQueryWrapper<MoldProduct>().eq(MoldProduct::getMoldId, mold.getId()));
        vo.setProducts(products);

        List<MoldPart> parts = moldPartMapper.selectList(
                new LambdaQueryWrapper<MoldPart>().eq(MoldPart::getMoldId, mold.getId()));
        vo.setParts(parts);

        List<MoldMaintenance> maintenances = moldMaintenanceMapper.selectList(
                new LambdaQueryWrapper<MoldMaintenance>().eq(MoldMaintenance::getMoldId, mold.getId())
                        .orderByDesc(MoldMaintenance::getCreateTime));
        vo.setMaintenances(maintenances);

        List<MoldTrial> trials = moldTrialMapper.selectList(
                new LambdaQueryWrapper<MoldTrial>().eq(MoldTrial::getMoldId, mold.getId())
                        .orderByDesc(MoldTrial::getCreateTime));
        vo.setTrials(trials);

        List<MoldLifecycleLog> lifecycleLogs = moldLifecycleLogMapper.selectList(
                new LambdaQueryWrapper<MoldLifecycleLog>().eq(MoldLifecycleLog::getMoldId, mold.getId())
                        .orderByDesc(MoldLifecycleLog::getCreateTime));
        vo.setLifecycleLogs(lifecycleLogs);

        return vo;
    }
}