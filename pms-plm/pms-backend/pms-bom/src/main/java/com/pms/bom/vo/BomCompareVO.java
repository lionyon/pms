package com.pms.bom.vo;

import lombok.Data;
import java.util.List;

@Data
public class BomCompareVO {
    private Long sourceBomId;
    private String sourceVersion;
    private Long targetBomId;
    private String targetVersion;
    private Integer totalChanges;
    private Integer addedCount;
    private Integer deletedCount;
    private Integer modifiedCount;
    private Integer unchangedCount;
    private List<CompareItem> addedItems;
    private List<CompareItem> deletedItems;
    private List<CompareItem> modifiedItems;

    @Data
    public static class CompareItem {
        private String partCode;
        private String partName;
        private String changeType;
        private String sourceValue;
        private String targetValue;
    }
}