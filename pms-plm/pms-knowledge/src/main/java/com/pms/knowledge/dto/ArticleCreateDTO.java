package com.pms.knowledge.dto;

import lombok.Data;

@Data
public class ArticleCreateDTO {
    private Long categoryId;
    private String title;
    private String summary;
    private String content;
    private String tags;
    private String coverImage;
}
