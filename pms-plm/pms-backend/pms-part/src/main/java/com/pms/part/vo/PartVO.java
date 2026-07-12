package com.pms.part.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PartVO {
    private Long id;
    private String partCode;
    private String partName;
    private String partType;
    private String specification;
    private String material;
    private BigDecimal weight;
    private String unit;
    private String categoryId;
    private String categoryName;
    private String status;
    private String supplierCode;
    private String supplierName;
    private BigDecimal price;
    private String drawingNo;
    private String remark;
    private CategoryInfo category;
    private List<SupplierInfo> suppliers;
    private List<UsageInfo> usages;
    private List<MoldInfo> molds;
    private LocalDateTime createTime;
    private String createBy;

    @Data
    public static class CategoryInfo {
        private Long id;
        private String categoryName;
        private String categoryCode;
        private Long parentId;
    }

    @Data
    public static class SupplierInfo {
        private Long id;
        private String supplierCode;
        private String supplierName;
        private String contactPerson;
        private String contactPhone;
        private BigDecimal price;
        private Integer leadTime;
        private Boolean isPrimary;
    }

    @Data
    public static class UsageInfo {
        private Long id;
        private Long productId;
        private String productCode;
        private String productName;
        private Long bomId;
        private String bomCode;
        private BigDecimal quantity;
    }

    @Data
    public static class MoldInfo {
        private Long id;
        private Long moldId;
        private String moldCode;
        private String moldName;
        private String moldType;
        private String status;
    }
}