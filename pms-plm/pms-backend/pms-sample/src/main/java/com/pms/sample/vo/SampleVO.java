package com.pms.sample.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SampleVO {
    private Long id;
    private String sampleCode;
    private String sampleName;
    private String sampleType;
    private String material;
    private String color;
    private String texture;
    private String specification;
    private BigDecimal labL;
    private BigDecimal labA;
    private BigDecimal labB;
    private String status;
    private Long productId;
    private String productName;
    private String supplier;
    private String manufacturer;
    private LocalDate producedDate;
    private LocalDate receivedDate;
    private String storageLocation;
    private Integer quantity;
    private String unit;
    private String remark;
    private String filePath;
    private List<SampleAttachment> attachments;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String createBy;

    @Data
    public static class SampleAttachment {
        private Long id;
        private String fileName;
        private String filePath;
        private Long fileSize;
        private String fileType;
    }
}