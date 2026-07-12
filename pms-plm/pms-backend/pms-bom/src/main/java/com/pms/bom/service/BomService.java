package com.pms.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.bom.dto.*;
import com.pms.bom.entity.BomHeader;
import com.pms.bom.vo.BomCompareVO;
import com.pms.bom.vo.BomTreeVO;
import com.pms.bom.vo.BomVO;

import java.util.List;

public interface BomService extends IService<BomHeader> {
    BomVO create(BomCreateDTO dto);
    BomVO update(BomUpdateDTO dto);
    void delete(Long id);
    BomVO getById(Long id);
    List<BomVO> list(BomQueryDTO dto);
    List<BomTreeVO> buildTree(Long bomId);
    BomVO copy(Long bomId);
    BomVO createNewVersion(Long bomId);
    BomCompareVO compare(BomCompareDTO dto);
    List<BomTreeVO> explode(Long bomId, Long itemId);
    List<BomVO> findWhereUsed(Long partId);
    void importBom(BomCreateDTO dto);
    void exportBom(Long bomId, javax.servlet.http.HttpServletResponse response);
}