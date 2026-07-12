package com.pms.bom.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.bom.dto.*;
import com.pms.bom.entity.*;
import com.pms.bom.mapper.*;
import com.pms.bom.service.BomService;
import com.pms.bom.vo.BomCompareVO;
import com.pms.bom.vo.BomTreeVO;
import com.pms.bom.vo.BomVO;
import com.pms.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BomServiceImpl extends ServiceImpl<BomHeaderMapper, BomHeader> implements BomService {

    private final BomItemMapper bomItemMapper;
    private final BomVersionLogMapper bomVersionLogMapper;
    private final BomCompareResultMapper bomCompareResultMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bom", allEntries = true)
    public BomVO create(BomCreateDTO dto) {
        BomHeader bom = new BomHeader();
        bom.setBomCode(generateCode());
        bom.setBomName(dto.getBomName());
        bom.setBomType(dto.getBomType());
        bom.setVersion("V1.0");
        bom.setProductId(dto.getProductId());
        bom.setProductCode(dto.getProductCode());
        bom.setProductName(dto.getProductName());
        bom.setStatus("DRAFT");
        bom.setIsLatest(true);
        bom.setRemark(dto.getRemark());
        save(bom);

        if (CollUtil.isNotEmpty(dto.getItems())) {
            saveItems(bom.getId(), dto.getItems(), null);
        }
        bom.setTotalItems(dto.getItems() != null ? dto.getItems().size() : 0);
        updateById(bom);

        addVersionLog(bom.getId(), null, bom.getVersion(), "CREATE", "创建BOM");
        log.info("Created BOM: {}", bom.getBomCode());
        return toVO(bom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bom", allEntries = true)
    public BomVO update(BomUpdateDTO dto) {
        BomHeader bom = getById(dto.getId());
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }
        if (StrUtil.isNotBlank(dto.getBomName())) bom.setBomName(dto.getBomName());
        if (StrUtil.isNotBlank(dto.getStatus())) bom.setStatus(dto.getStatus());
        if (StrUtil.isNotBlank(dto.getRemark())) bom.setRemark(dto.getRemark());
        updateById(bom);

        if (dto.getItems() != null) {
            bomItemMapper.delete(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bom.getId()));
            saveItems(bom.getId(), dto.getItems(), null);
            bom.setTotalItems(dto.getItems().size());
            updateById(bom);
        }
        log.info("Updated BOM: {}", bom.getBomCode());
        return toVO(bom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bom", allEntries = true)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("BOM不存在");
        }
        removeById(id);
        bomItemMapper.delete(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, id));
        bomVersionLogMapper.delete(new LambdaQueryWrapper<BomVersionLog>().eq(BomVersionLog::getBomId, id));
        log.info("Deleted BOM: {}", id);
    }

    @Override
    @Cacheable(value = "bom", key = "#id")
    public BomVO getById(Long id) {
        BomHeader bom = super.getById(id);
        return bom == null ? null : toVO(bom);
    }

    @Override
    public List<BomVO> list(BomQueryDTO dto) {
        LambdaQueryWrapper<BomHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(dto.getBomCode()), BomHeader::getBomCode, dto.getBomCode())
                .like(StrUtil.isNotBlank(dto.getBomName()), BomHeader::getBomName, dto.getBomName())
                .eq(StrUtil.isNotBlank(dto.getBomType()), BomHeader::getBomType, dto.getBomType())
                .eq(dto.getProductId() != null, BomHeader::getProductId, dto.getProductId())
                .eq(StrUtil.isNotBlank(dto.getVersion()), BomHeader::getVersion, dto.getVersion())
                .eq(StrUtil.isNotBlank(dto.getStatus()), BomHeader::getStatus, dto.getStatus())
                .orderByDesc(BomHeader::getCreateTime);
        Page<BomHeader> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<BomTreeVO> buildTree(Long bomId) {
        List<BomItem> items = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId).orderByAsc(BomItem::getSortOrder));
        return buildTreeNodes(items, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomVO copy(Long bomId) {
        BomHeader source = getById(bomId);
        if (source == null) {
            throw new BusinessException("源BOM不存在");
        }
        BomHeader newBom = new BomHeader();
        newBom.setBomCode(generateCode());
        newBom.setBomName(source.getBomName() + "_副本");
        newBom.setBomType(source.getBomType());
        newBom.setVersion("V1.0");
        newBom.setProductId(source.getProductId());
        newBom.setProductCode(source.getProductCode());
        newBom.setProductName(source.getProductName());
        newBom.setStatus("DRAFT");
        newBom.setIsLatest(true);
        newBom.setRemark("复制自 " + source.getBomCode());
        save(newBom);

        List<BomItem> items = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId));
        Map<Long, Long> idMap = new HashMap<>();
        for (BomItem item : items) {
            BomItem newItem = new BomItem();
            BeanUtil.copyProperties(item, newItem, "id", "bomId", "createTime", "createBy", "deleted");
            newItem.setBomId(newBom.getId());
            newItem.setParentId(item.getParentId() != null ? idMap.getOrDefault(item.getParentId(), null) : null);
            bomItemMapper.insert(newItem);
            idMap.put(item.getId(), newItem.getId());
        }
        newBom.setTotalItems(items.size());
        updateById(newBom);
        log.info("Copied BOM {} -> {}", bomId, newBom.getBomCode());
        return toVO(newBom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomVO createNewVersion(Long bomId) {
        BomHeader bom = getById(bomId);
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }
        String oldVersion = bom.getVersion();
        String newVersion = incrementVersion(oldVersion);

        BomHeader newBom = new BomHeader();
        BeanUtil.copyProperties(bom, newBom, "id", "version", "isLatest", "createTime", "createBy", "deleted");
        newBom.setVersion(newVersion);
        newBom.setIsLatest(true);
        newBom.setStatus("DRAFT");
        save(newBom);

        bom.setIsLatest(false);
        updateById(bom);

        List<BomItem> items = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId));
        for (BomItem item : items) {
            BomItem newItem = new BomItem();
            BeanUtil.copyProperties(item, newItem, "id", "bomId", "createTime", "createBy", "deleted");
            newItem.setBomId(newBom.getId());
            bomItemMapper.insert(newItem);
        }
        newBom.setTotalItems(items.size());
        updateById(newBom);

        addVersionLog(newBom.getId(), oldVersion, newVersion, "VERSION_UP", "版本升级");
        log.info("Created new version of BOM {}: {} -> {}", bomId, oldVersion, newVersion);
        return toVO(newBom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomCompareVO compare(BomCompareDTO dto) {
        BomHeader sourceBom = getById(dto.getSourceBomId());
        BomHeader targetBom = getById(dto.getTargetBomId());
        if (sourceBom == null || targetBom == null) {
            throw new BusinessException("BOM不存在");
        }
        List<BomItem> sourceItems = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, dto.getSourceBomId()));
        List<BomItem> targetItems = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, dto.getTargetBomId()));

        Map<String, BomItem> sourceMap = sourceItems.stream().collect(Collectors.toMap(BomItem::getPartCode, i -> i, (a, b) -> a));
        Map<String, BomItem> targetMap = targetItems.stream().collect(Collectors.toMap(BomItem::getPartCode, i -> i, (a, b) -> a));

        List<BomCompareVO.CompareItem> added = new ArrayList<>();
        List<BomCompareVO.CompareItem> deleted = new ArrayList<>();
        List<BomCompareVO.CompareItem> modified = new ArrayList<>();
        int unchanged = 0;

        // Find added and modified
        for (BomItem target : targetItems) {
            if (!sourceMap.containsKey(target.getPartCode())) {
                added.add(buildCompareItem(target.getPartCode(), target.getPartName(), "ADDED", null, String.valueOf(target.getQuantity())));
            } else {
                BomItem source = sourceMap.get(target.getPartCode());
                if (!Objects.equals(source.getQuantity(), target.getQuantity())) {
                    modified.add(buildCompareItem(target.getPartCode(), target.getPartName(), "MODIFIED",
                            String.valueOf(source.getQuantity()), String.valueOf(target.getQuantity())));
                } else {
                    unchanged++;
                }
            }
        }

        // Find deleted
        for (BomItem source : sourceItems) {
            if (!targetMap.containsKey(source.getPartCode())) {
                deleted.add(buildCompareItem(source.getPartCode(), source.getPartName(), "DELETED", String.valueOf(source.getQuantity()), null));
            }
        }

        // Save compare results
        for (BomCompareVO.CompareItem ci : added) {
            saveCompareResult(dto.getSourceBomId(), dto.getTargetBomId(), sourceBom.getVersion(), targetBom.getVersion(),
                    ci.getPartCode(), ci.getPartName(), ci.getChangeType(), ci.getSourceValue(), ci.getTargetValue());
        }
        for (BomCompareVO.CompareItem ci : deleted) {
            saveCompareResult(dto.getSourceBomId(), dto.getTargetBomId(), sourceBom.getVersion(), targetBom.getVersion(),
                    ci.getPartCode(), ci.getPartName(), ci.getChangeType(), ci.getSourceValue(), ci.getTargetValue());
        }
        for (BomCompareVO.CompareItem ci : modified) {
            saveCompareResult(dto.getSourceBomId(), dto.getTargetBomId(), sourceBom.getVersion(), targetBom.getVersion(),
                    ci.getPartCode(), ci.getPartName(), ci.getChangeType(), ci.getSourceValue(), ci.getTargetValue());
        }

        BomCompareVO vo = new BomCompareVO();
        vo.setSourceBomId(dto.getSourceBomId());
        vo.setSourceVersion(sourceBom.getVersion());
        vo.setTargetBomId(dto.getTargetBomId());
        vo.setTargetVersion(targetBom.getVersion());
        vo.setAddedCount(added.size());
        vo.setDeletedCount(deleted.size());
        vo.setModifiedCount(modified.size());
        vo.setUnchangedCount(unchanged);
        vo.setTotalChanges(added.size() + deleted.size() + modified.size());
        vo.setAddedItems(added);
        vo.setDeletedItems(deleted);
        vo.setModifiedItems(modified);
        return vo;
    }

    @Override
    public List<BomTreeVO> explode(Long bomId, Long itemId) {
        List<BomItem> items = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId));
        return buildTreeNodes(items, itemId);
    }

    @Override
    public List<BomVO> findWhereUsed(Long partId) {
        List<BomItem> items = bomItemMapper.selectList(
                new LambdaQueryWrapper<BomItem>().eq(BomItem::getPartId, partId));
        if (CollUtil.isEmpty(items)) {
            return Collections.emptyList();
        }
        Set<Long> bomIds = items.stream().map(BomItem::getBomId).collect(Collectors.toSet());
        return listByIds(new ArrayList<>(bomIds)).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importBom(BomCreateDTO dto) {
        create(dto);
    }

    @Override
    public void exportBom(Long bomId, HttpServletResponse response) {
        try {
            List<BomItem> items = bomItemMapper.selectList(
                    new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId).orderByAsc(BomItem::getSortOrder));
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("BOM数据_" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN), "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), BomItem.class).sheet("BOM").doWrite(items);
        } catch (IOException e) {
            log.error("Export BOM failed", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }

    // ========== Helper Methods ==========

    private void saveItems(Long bomId, List<BomItemDTO> itemDTOs, Long parentId) {
        for (int i = 0; i < itemDTOs.size(); i++) {
            BomItemDTO dto = itemDTOs.get(i);
            BomItem item = new BomItem();
            item.setBomId(bomId);
            item.setParentId(parentId);
            item.setItemCode(dto.getItemCode() != null ? dto.getItemCode() : "ITM" + System.currentTimeMillis() + i);
            item.setItemName(dto.getItemName());
            item.setItemType(dto.getItemType());
            item.setPartId(dto.getPartId());
            item.setPartCode(dto.getPartCode());
            item.setPartName(dto.getPartName());
            item.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : BigDecimal.ONE);
            item.setUnit(dto.getUnit() != null ? dto.getUnit() : "pcs");
            item.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : i + 1);
            item.setLevel(parentId != null ? 1 : 0);
            item.setRemark(dto.getRemark());
            bomItemMapper.insert(item);
        }
    }

    private List<BomTreeVO> buildTreeNodes(List<BomItem> items, Long parentId) {
        List<BomTreeVO> nodes = new ArrayList<>();
        for (BomItem item : items) {
            if (Objects.equals(item.getParentId(), parentId)) {
                BomTreeVO node = new BomTreeVO();
                BeanUtil.copyProperties(item, node);
                node.setChildren(buildTreeNodes(items, item.getId()));
                nodes.add(node);
            }
        }
        return nodes;
    }

    private void addVersionLog(Long bomId, String fromVersion, String toVersion, String changeType, String description) {
        BomVersionLog log = new BomVersionLog();
        log.setBomId(bomId);
        log.setFromVersion(fromVersion);
        log.setToVersion(toVersion);
        log.setChangeType(changeType);
        log.setChangeDescription(description);
        bomVersionLogMapper.insert(log);
    }

    private void saveCompareResult(Long sourceBomId, Long targetBomId, String sourceVersion, String targetVersion,
                                   String partCode, String partName, String changeType, String sourceValue, String targetValue) {
        BomCompareResult result = new BomCompareResult();
        result.setSourceBomId(sourceBomId);
        result.setTargetBomId(targetBomId);
        result.setSourceVersion(sourceVersion);
        result.setTargetVersion(targetVersion);
        result.setPartCode(partCode);
        result.setPartName(partName);
        result.setChangeType(changeType);
        result.setSourceValue(sourceValue);
        result.setTargetValue(targetValue);
        bomCompareResultMapper.insert(result);
    }

    private BomCompareVO.CompareItem buildCompareItem(String partCode, String partName, String changeType,
                                                       String sourceValue, String targetValue) {
        BomCompareVO.CompareItem ci = new BomCompareVO.CompareItem();
        ci.setPartCode(partCode);
        ci.setPartName(partName);
        ci.setChangeType(changeType);
        ci.setSourceValue(sourceValue);
        ci.setTargetValue(targetValue);
        return ci;
    }

    private String incrementVersion(String version) {
        if (StrUtil.isBlank(version)) return "V1.0";
        try {
            String num = version.replaceAll("[^0-9.]", "");
            String[] parts = num.split("\\.");
            int major = Integer.parseInt(parts[0]);
            return "V" + (major + 1) + ".0";
        } catch (Exception e) {
            return "V1.0";
        }
    }

    private BomVO toVO(BomHeader bom) {
        BomVO vo = BeanUtil.copyProperties(bom, BomVO.class);
        vo.setBomTree(buildTree(bom.getId()));
        List<BomVersionLog> logs = bomVersionLogMapper.selectList(
                new LambdaQueryWrapper<BomVersionLog>().eq(BomVersionLog::getBomId, bom.getId()).orderByDesc(BomVersionLog::getCreateTime));
        if (CollUtil.isNotEmpty(logs)) {
            vo.setVersionLogs(logs.stream().map(l -> {
                BomVO.BomVersionLogVO lv = new BomVO.BomVersionLogVO();
                lv.setId(l.getId());
                lv.setFromVersion(l.getFromVersion());
                lv.setToVersion(l.getToVersion());
                lv.setChangeType(l.getChangeType());
                lv.setChangeDescription(l.getChangeDescription());
                lv.setOperatorName(l.getOperatorName());
                lv.setCreateTime(l.getCreateTime());
                return lv;
            }).collect(Collectors.toList()));
        }
        return vo;
    }

    private synchronized String generateCode() {
        return "BM" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000));
    }
}