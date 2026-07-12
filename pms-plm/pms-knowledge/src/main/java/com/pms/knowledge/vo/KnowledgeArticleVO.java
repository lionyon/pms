package com.pms.knowledge.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeArticleVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String summary;
    private String content;
    private String tags;
    private String coverImage;
    private Integer viewCount;
    private Integer likeCount;
    private Integer isTop;
    private Integer isHot;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String createByName;
}
