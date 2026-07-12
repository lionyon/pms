package com.pms.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.knowledge.entity.KnowledgeCategory;
import com.pms.knowledge.vo.CategoryTreeVO;
import java.util.List;

public interface KnowledgeCategoryService extends IService<KnowledgeCategory> {
    List<CategoryTreeVO> tree();
    List<KnowledgeCategory> listByParentId(Long parentId);
}
