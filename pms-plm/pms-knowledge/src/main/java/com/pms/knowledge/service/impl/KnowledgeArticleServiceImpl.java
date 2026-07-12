package com.pms.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.knowledge.dto.ArticleCreateDTO;
import com.pms.knowledge.dto.ArticleUpdateDTO;
import com.pms.knowledge.dto.KnowledgeQueryDTO;
import com.pms.knowledge.entity.KnowledgeArticle;
import com.pms.knowledge.entity.KnowledgeCategory;
import com.pms.knowledge.mapper.KnowledgeArticleMapper;
import com.pms.knowledge.service.KnowledgeArticleService;
import com.pms.knowledge.service.KnowledgeCategoryService;
import com.pms.knowledge.vo.KnowledgeArticleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgeArticleServiceImpl extends ServiceImpl<KnowledgeArticleMapper, KnowledgeArticle> implements KnowledgeArticleService {

    @Autowired
    private KnowledgeCategoryService categoryService;

    @Override
    public Page<KnowledgeArticleVO> page(KnowledgeQueryDTO dto) {
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(dto.getCategoryId() != null, KnowledgeArticle::getCategoryId, dto.getCategoryId())
                .eq(dto.getStatus() != null, KnowledgeArticle::getStatus, dto.getStatus())
                .eq(dto.getIsTop() != null, KnowledgeArticle::getIsTop, dto.getIsTop())
                .eq(dto.getIsHot() != null, KnowledgeArticle::getIsHot, dto.getIsHot());
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w.like(KnowledgeArticle::getTitle, dto.getKeyword())
                    .or().like(KnowledgeArticle::getSummary, dto.getKeyword()));
        }
        wrapper.orderByDesc(KnowledgeArticle::getIsTop)
                .orderByDesc(KnowledgeArticle::getCreateTime);
        Page<KnowledgeArticle> page = new Page<>(dto.getPage(), dto.getSize());
        Page<KnowledgeArticle> result = page(page, wrapper);
        List<KnowledgeArticleVO> vos = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        Page<KnowledgeArticleVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(vos);
        return voPage;
    }

    @Override
    public KnowledgeArticleVO detail(Long id) {
        KnowledgeArticle article = getById(id);
        if (article == null) return null;
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);
        updateById(article);
        return toVO(article);
    }

    @Override
    public void create(ArticleCreateDTO dto) {
        KnowledgeArticle article = new KnowledgeArticle();
        BeanUtils.copyProperties(dto, article);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setIsTop(0);
        article.setIsHot(0);
        article.setStatus(1);
        save(article);
    }

    @Override
    public void update(ArticleUpdateDTO dto) {
        KnowledgeArticle article = getById(dto.getId());
        if (article == null) return;
        BeanUtils.copyProperties(dto, article);
        updateById(article);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void like(Long id) {
        KnowledgeArticle article = getById(id);
        if (article != null) {
            article.setLikeCount(article.getLikeCount() == null ? 1 : article.getLikeCount() + 1);
            updateById(article);
        }
    }

    @Override
    public void top(Long id) {
        KnowledgeArticle article = getById(id);
        if (article != null) {
            article.setIsTop(article.getIsTop() == 1 ? 0 : 1);
            updateById(article);
        }
    }

    @Override
    public void hot(Long id) {
        KnowledgeArticle article = getById(id);
        if (article != null) {
            article.setIsHot(article.getIsHot() == 1 ? 0 : 1);
            updateById(article);
        }
    }

    @Override
    public List<KnowledgeArticleVO> hotList() {
        List<KnowledgeArticle> list = list(new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getIsHot, 1).eq(KnowledgeArticle::getStatus, 1)
                .orderByDesc(KnowledgeArticle::getViewCount).last("limit 10"));
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<KnowledgeArticleVO> latestList() {
        List<KnowledgeArticle> list = list(new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getStatus, 1)
                .orderByDesc(KnowledgeArticle::getCreateTime).last("limit 10"));
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    private KnowledgeArticleVO toVO(KnowledgeArticle article) {
        KnowledgeArticleVO vo = new KnowledgeArticleVO();
        BeanUtils.copyProperties(article, vo);
        if (article.getCategoryId() != null) {
            KnowledgeCategory cat = categoryService.getById(article.getCategoryId());
            if (cat != null) vo.setCategoryName(cat.getName());
        }
        return vo;
    }
}
