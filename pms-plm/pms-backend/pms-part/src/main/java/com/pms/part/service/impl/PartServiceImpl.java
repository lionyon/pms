package com.pms.part.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.part.dto.*;
import com.pms.part.entity.*;
import com.pms.part.mapper.*;
import com.pms.part.service.PartService;
import com.pms.part.vo.PartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartServiceImpl extends ServiceImpl<PartMapper, Part> implements PartService {

    private final PartCategoryMapper partCategoryMapper;
    private final PartSupplierMapper partSupplierMapper;
    private final PartUsageMapper partUsageMapper;
    private final PartMoldMapper partMoldMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "part", allEntries = true)
    public PartVO create(PartCreateDTO dto) {
        Part part = BeanUtil.copyProperties(dto, Part.class);
        part.setPartCode(generateCode());
        if (StrUtil.isBlank(part.getStatus())) {
            part.setStatus("ACTIVE");
        }
        save(part);
        log.info("Created part: {}", part.getPartCode());
        return toVO(part);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "part", allEntries = true)
    public PartVO update(PartUpdateDTO dto) {
        Part part = getById(dto.getId());
        if (part == null) {
            throw new BusinessException("零件不存在");
        }
        BeanUtil.copyProperties(dto, part, "id", "partCode", "createTime", "createBy", "deleted");
        updateById(part);
        log.info("Updated part: {}", part.getPartCode());
        return toVO(part);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "part", allEntries = true)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("零件不存在");
        }
        removeById(id);
        partSupplierMapper.delete(new LambdaQueryWrapper<PartSupplier>().eq(PartSupplier::getPartId, id));
        partUsageMapper.delete(new LambdaQueryWrapper<PartUsage>().eq(PartUsage::getPartId, id));
        partMoldMapper.delete(new LambdaQueryWrapper<PartMold>().eq(PartMold::getPartId, id));
        log.info("Deleted part: {}", id);
    }

    @Override
    @Cacheable(value = "part", key = "#id")
    public PartVO getById(Long id) {
        Part part = super.getById(id);
        return part == null ? null : toVO(part);
    }

    @Override
    public List<PartVO> list(PartQueryDTO dto) {
        LambdaQueryWrapper<Part> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(dto.getPartCode()), Part::getPartCode, dto.getPartCode())
                .like(StrUtil.isNotBlank(dto.getPartName()), Part::getPartName, dto.getPartName())
                .eq(StrUtil.isNotBlank(dto.getPartType()), Part::getPartType, dto.getPartType())
                .eq(StrUtil.isNotBlank(dto.getCategoryId()), Part::getCategoryId, dto.getCategoryId())
                .eq(StrUtil.isNotBlank(dto.getMaterial()), Part::getMaterial, dto.getMaterial())
                .eq(StrUtil.isNotBlank(dto.getStatus()), Part::getStatus, dto.getStatus())
                .eq(StrUtil.isNotBlank(dto.getSupplierCode()), Part::getSupplierCode, dto.getSupplierCode())
                .orderByDesc(Part::getCreateTime);
        Page<Part> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<PartCategory> getCategoryTree() {
        List<PartCategory> all = partCategoryMapper.selectList(
                new LambdaQueryWrapper<PartCategory>().orderByAsc(PartCategory::getSortOrder));
        return buildCategoryTree(all, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PartCategory createCategory(PartCategoryDTO dto) {
        PartCategory category = BeanUtil.copyProperties(dto, PartCategory.class);
        if (category.getCategoryCode() == null) {
            category.setCategoryCode("CAT" + System.currentTimeMillis());
        }
        if (category.getParentId() != null) {
            PartCategory parent = partCategoryMapper.selectById(category.getParentId());
            category.setLevel(parent != null && parent.getLevel() != null ? parent.getLevel() + 1 : 1);
        } else {
            category.setLevel(0);
        }
        partCategoryMapper.insert(category);
        return category;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(PartCategoryDTO dto) {
        PartCategory category = partCategoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        BeanUtil.copyProperties(dto, category, "id", "createTime", "createBy", "deleted", "level");
        partCategoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        List<PartCategory> children = partCategoryMapper.selectList(
                new LambdaQueryWrapper<PartCategory>().eq(PartCategory::getParentId, id));
        if (CollUtil.isNotEmpty(children)) {
            throw new BusinessException("存在子分类，无法删除");
        }
        partCategoryMapper.deleteById(id);
    }

    @Override
    public List<PartVO> findWhereUsed(Long partId) {
        List<PartUsage> usages = partUsageMapper.selectList(
                new LambdaQueryWrapper<PartUsage>().eq(PartUsage::getPartId, partId));
        if (CollUtil.isEmpty(usages)) {
            return Collections.emptyList();
        }
        List<PartVO> result = new ArrayList<>();
        PartVO vo = new PartVO();
        Part part = getById(partId);
        if (part != null) {
            vo.setPartCode(part.getPartCode());
            vo.setPartName(part.getPartName());
        }
        vo.setUsages(usages.stream().map(u -> {
            PartVO.UsageInfo ui = new PartVO.UsageInfo();
            ui.setId(u.getId());
            ui.setProductId(u.getProductId());
            ui.setProductCode(u.getProductCode());
            ui.setProductName(u.getProductName());
            ui.setBomId(u.getBomId());
            ui.setBomCode(u.getBomCode());
            ui.setQuantity(u.getQuantity());
            return ui;
        }).collect(Collectors.toList()));
        result.add(vo);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importParts(PartCreateDTO dto) {
        create(dto);
    }

    @Override
    public void exportParts(PartQueryDTO dto, HttpServletResponse response) {
        try {
            List<Part> parts = list(new LambdaQueryWrapper<Part>()
                    .like(StrUtil.isNotBlank(dto.getPartCode()), Part::getPartCode, dto.getPartCode())
                    .like(StrUtil.isNotBlank(dto.getPartName()), Part::getPartName, dto.getPartName())
                    .orderByDesc(Part::getCreateTime));
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("零件数据_" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN), "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), Part.class).sheet("零件数据").doWrite(parts);
        } catch (IOException e) {
            log.error("Export parts failed", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }

    // ========== Helper Methods ==========

    private List<PartCategory> buildCategoryTree(List<PartCategory> all, Long parentId) {
        List<PartCategory> tree = new ArrayList<>();
        for (PartCategory cat : all) {
            if (Objects.equals(cat.getParentId(), parentId)) {
                tree.add(cat);
            }
        }
        return tree;
    }

    private PartVO toVO(Part part) {
        PartVO vo = BeanUtil.copyProperties(part, PartVO.class);
        if (StrUtil.isNotBlank(part.getCategoryId())) {
            PartCategory category = partCategoryMapper.selectById(part.getCategoryId());
            if (category != null) {
                PartVO.CategoryInfo ci = new PartVO.CategoryInfo();
                ci.setId(category.getId());
                ci.setCategoryName(category.getCategoryName());
                ci.setCategoryCode(category.getCategoryCode());
                ci.setParentId(category.getParentId());
                vo.setCategory(ci);
            }
        }
        List<PartSupplier> suppliers = partSupplierMapper.selectList(
                new LambdaQueryWrapper<PartSupplier>().eq(PartSupplier::getPartId, part.getId()));
        vo.setSuppliers(suppliers.stream().map(s -> {
            PartVO.SupplierInfo si = new PartVO.SupplierInfo();
            si.setId(s.getId());
            si.setSupplierCode(s.getSupplierCode());
            si.setSupplierName(s.getSupplierName());
            si.setContactPerson(s.getContactPerson());
            si.setContactPhone(s.getContactPhone());
            si.setPrice(s.getPrice());
            si.setLeadTime(s.getLeadTime());
            si.setIsPrimary(s.getIsPrimary());
            return si;
        }).collect(Collectors.toList()));
        List<PartUsage> usages = partUsageMapper.selectList(
                new LambdaQueryWrapper<PartUsage>().eq(PartUsage::getPartId, part.getId()));
        vo.setUsages(usages.stream().map(u -> {
            PartVO.UsageInfo ui = new PartVO.UsageInfo();
            ui.setId(u.getId());
            ui.setProductId(u.getProductId());
            ui.setProductCode(u.getProductCode());
            ui.setProductName(u.getProductName());
            ui.setBomId(u.getBomId());
            ui.setBomCode(u.getBomCode());
            ui.setQuantity(u.getQuantity());
            return ui;
        }).collect(Collectors.toList()));
        List<PartMold> molds = partMoldMapper.selectList(
                new LambdaQueryWrapper<PartMold>().eq(PartMold::getPartId, part.getId()));
        vo.setMolds(molds.stream().map(m -> {
            PartVO.MoldInfo mi = new PartVO.MoldInfo();
            mi.setId(m.getId());
            mi.setMoldId(m.getMoldId());
            mi.setMoldCode(m.getMoldCode());
            mi.setMoldName(m.getMoldName());
            mi.setMoldType(m.getMoldType());
            mi.setStatus(m.getStatus());
            return mi;
        }).collect(Collectors.toList()));
        return vo;
    }

    private synchronized String generateCode() {
        return "PT" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000));
    }
}