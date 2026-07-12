package com.pms.bom.dto;

import lombok.Data;

@Data
public class BomQueryDTO {
    private String bomCode;
    private String bomName;
    private String bomType;
    private Long productId;
    private String version;
    private String status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}