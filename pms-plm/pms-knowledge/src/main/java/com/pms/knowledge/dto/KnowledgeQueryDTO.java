package com.pms.knowledge.dto;

import lombok.Data;

@Data
public class KnowledgeQueryDTO {
    private Long categoryId;
    private String keyword;
    private String tags;
    private Integer status;
    private Integer isTop;
    private Integer isHot;
    private Integer page = 1;
    private Integer size = 10;
}
