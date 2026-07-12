package com.pms.product.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductVO {
    private Long id;
    private String productCode;
    private String productName;
    private String productType;
    private String category;
    private String brand;
    private String model;
    private String specification;
    private String unit;
    private BigDecimal price;
    private String status;
    private String description;
    private String remark;
    private LocalDate launchDate;
    private List<SampleRelation> samples;
    private List<MoldRelation> molds;
    private List<PartRelation> parts;
    private List<BomRelation> boms;
    private List<CostRelation> costs;
    private LocalDateTime createTime;
    private String createBy;

    @Data
    public static class SampleRelation {
        private Long id;
        private Long sampleId;
        private String sampleCode;
        private String sampleName;
        private Integer quantity;
    }

    @Data
    public static class MoldRelation {
        private Long id;
        private Long moldId;
        private String moldCode;
        private String moldName;
        private String moldType;
        private String status;
    }

    @Data
    public static class PartRelation {
        private Long partId;
        private String partCode;
        private String partName;
        private Integer quantity;
    }

    @Data
    public static class BomRelation {
        private Long bomId;
        private String bomCode;
        private String bomVersion;
    }

    @Data
    public static class CostRelation {
        private Long id;
        private String costType;
        private String costName;
        private BigDecimal amount;
        private String currency;
    }
}