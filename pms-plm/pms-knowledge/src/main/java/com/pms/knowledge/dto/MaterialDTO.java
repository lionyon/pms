package com.pms.knowledge.dto;

import lombok.Data;

@Data
public class MaterialDTO {
    private Long id;
    private String materialNo;
    private String materialName;
    private String materialType;
    private String density;
    private String price;
    private String supplier;
    private String description;
}
