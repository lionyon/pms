package com.pms.knowledge.dto;

import lombok.Data;

@Data
public class StandardPartDTO {
    private Long id;
    private String partNo;
    private String partName;
    private String specification;
    private String material;
    private String standard;
    private String supplier;
    private String unit;
    private String imageUrl;
    private String modelFile;
    private Long categoryId;
}
