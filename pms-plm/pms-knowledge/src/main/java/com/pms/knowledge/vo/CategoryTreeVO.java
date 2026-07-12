package com.pms.knowledge.vo;

import lombok.Data;
import java.util.List;

@Data
public class CategoryTreeVO {
    private Long id;
    private Long parentId;
    private String name;
    private String icon;
    private Integer sort;
    private List<CategoryTreeVO> children;
}
