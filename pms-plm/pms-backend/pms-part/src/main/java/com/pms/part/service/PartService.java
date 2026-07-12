package com.pms.part.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.part.dto.*;
import com.pms.part.entity.Part;
import com.pms.part.entity.PartCategory;
import com.pms.part.vo.PartVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface PartService extends IService<Part> {
    PartVO create(PartCreateDTO dto);
    PartVO update(PartUpdateDTO dto);
    void delete(Long id);
    PartVO getById(Long id);
    List<PartVO> list(PartQueryDTO dto);
    List<PartCategory> getCategoryTree();
    PartCategory createCategory(PartCategoryDTO dto);
    void updateCategory(PartCategoryDTO dto);
    void deleteCategory(Long id);
    List<PartVO> findWhereUsed(Long partId);
    void importParts(PartCreateDTO dto);
    void exportParts(PartQueryDTO dto, HttpServletResponse response);
}