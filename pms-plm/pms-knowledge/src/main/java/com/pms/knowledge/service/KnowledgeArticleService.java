package com.pms.knowledge.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.knowledge.dto.ArticleCreateDTO;
import com.pms.knowledge.dto.ArticleUpdateDTO;
import com.pms.knowledge.dto.KnowledgeQueryDTO;
import com.pms.knowledge.entity.KnowledgeArticle;
import com.pms.knowledge.vo.KnowledgeArticleVO;

public interface KnowledgeArticleService extends IService<KnowledgeArticle> {
    Page<KnowledgeArticleVO> page(KnowledgeQueryDTO dto);
    KnowledgeArticleVO detail(Long id);
    void create(ArticleCreateDTO dto);
    void update(ArticleUpdateDTO dto);
    void delete(Long id);
    void like(Long id);
    void top(Long id);
    void hot(Long id);
    List<KnowledgeArticleVO> hotList();
    List<KnowledgeArticleVO> latestList();
}
