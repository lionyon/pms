package com.pms.knowledge.dto;

import lombok.Data;

@Data
public class ArticleUpdateDTO {
    private Long id;
    private Long categoryId;
    private String title;
    private String summary;
    private String content;
    private String tags;
    private String coverImage;
    private Integer status;
}
