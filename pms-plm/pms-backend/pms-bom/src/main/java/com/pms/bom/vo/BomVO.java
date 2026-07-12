package com.pms.bom.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BomVO {
    private Long id;
    private String bomCode;
    private String bomName;
    private String bomType;
    private String version;
    private Long productId;
    private String productCode;
    private String productName;
    private String status;
    private Integer totalItems;
    private String remark;
    private Boolean isLatest;
    private List<BomTreeVO> bomTree;
    private List<BomVersionLogVO> versionLogs;
    private LocalDateTime createTime;
    private String createBy;

    @Data
    public static class BomVersionLogVO {
        private Long id;
        private String fromVersion;
        private String toVersion;
        private String changeType;
        private String changeDescription;
        private String operatorName;
        private LocalDateTime createTime;
    }
}