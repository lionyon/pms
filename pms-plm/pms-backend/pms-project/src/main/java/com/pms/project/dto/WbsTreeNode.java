package com.pms.project.dto;

import lombok.Data;
import java.util.List;

@Data
public class WbsTreeNode {
    private Long id;
    private Long parentId;
    private String name;
    private String type;
    private String status;
    private Double progress;
    private String assigneeName;
    private List<WbsTreeNode> children;
}