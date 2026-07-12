package com.pms.knowledge.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.knowledge.dto.ArticleCreateDTO;
import com.pms.knowledge.dto.ArticleUpdateDTO;
import com.pms.knowledge.dto.KnowledgeQueryDTO;
import com.pms.knowledge.service.KnowledgeArticleService;
import com.pms.knowledge.vo.KnowledgeArticleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/knowledge/article")
public class KnowledgeArticleController {

    @Autowired
    private KnowledgeArticleService articleService;

    @GetMapping("/page")
    public Page<KnowledgeArticleVO> page(KnowledgeQueryDTO dto) {
        return articleService.page(dto);
    }

    @GetMapping("/{id}")
    public KnowledgeArticleVO detail(@PathVariable Long id) {
        return articleService.detail(id);
    }

    @PostMapping
    public void create(@RequestBody ArticleCreateDTO dto) {
        articleService.create(dto);
    }

    @PutMapping
    public void update(@RequestBody ArticleUpdateDTO dto) {
        articleService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        articleService.delete(id);
    }

    @PostMapping("/{id}/like")
    public void like(@PathVariable Long id) {
        articleService.like(id);
    }

    @PostMapping("/{id}/top")
    public void top(@PathVariable Long id) {
        articleService.top(id);
    }

    @PostMapping("/{id}/hot")
    public void hot(@PathVariable Long id) {
        articleService.hot(id);
    }

    @GetMapping("/hot")
    public List<KnowledgeArticleVO> hotList() {
        return articleService.hotList();
    }

    @GetMapping("/latest")
    public List<KnowledgeArticleVO> latestList() {
        return articleService.latestList();
    }
}
