package com.pms.project.vo;

import lombok.Data;
import java.util.List;

@Data
public class WbsTreeVO {
    private Long projectId;
    private String projectName;
    private List<WbsTreeNodeVO> nodes;

    @Data
    public static class WbsTreeNodeVO {
        private Long id;
        private Long parentId;
        private String name;
        private String type;
        private String status;
        private Double progress;
        private String assigneeName;
        private Integer sortOrder;
        private List<WbsTreeNodeVO> children;
    }
}