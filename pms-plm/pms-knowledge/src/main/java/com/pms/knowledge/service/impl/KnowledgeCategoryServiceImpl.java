package com.pms.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.knowledge.entity.KnowledgeCategory;
import com.pms.knowledge.mapper.KnowledgeCategoryMapper;
import com.pms.knowledge.service.KnowledgeCategoryService;
import com.pms.knowledge.vo.CategoryTreeVO;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeCategoryServiceImpl extends ServiceImpl<KnowledgeCategoryMapper, KnowledgeCategory> implements KnowledgeCategoryService {

    @Override
    public List<CategoryTreeVO> tree() {
        List<KnowledgeCategory> all = list(new LambdaQueryWrapper<KnowledgeCategory>().orderByAsc(KnowledgeCategory::getSort));
        List<CategoryTreeVO> roots = all.stream().filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .map(this::toVO).collect(Collectors.toList());
        for (CategoryTreeVO root : roots) {
            buildChildren(root, all);
        }
        return roots;
    }

    private void buildChildren(CategoryTreeVO parent, List<KnowledgeCategory> all) {
        List<CategoryTreeVO> children = all.stream()
                .filter(c -> parent.getId().equals(c.getParentId()))
                .map(this::toVO).collect(Collectors.toList());
        parent.setChildren(children);
        for (CategoryTreeVO child : children) {
            buildChildren(child, all);
        }
    }

    private CategoryTreeVO toVO(KnowledgeCategory c) {
        CategoryTreeVO vo = new CategoryTreeVO();
        vo.setId(c.getId());
        vo.setParentId(c.getParentId());
        vo.setName(c.getName());
        vo.setIcon(c.getIcon());
        vo.setSort(c.getSort());
        vo.setChildren(new ArrayList<>());
        return vo;
    }

    @Override
    public List<KnowledgeCategory> listByParentId(Long parentId) {
        return list(new LambdaQueryWrapper<KnowledgeCategory>()
                .eq(parentId != null, KnowledgeCategory::getParentId, parentId)
                .orderByAsc(KnowledgeCategory::getSort));
    }
}
