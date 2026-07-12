package com.pms.common.model;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class TreeNode<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long parentId;
    private String name;
    private List<T> children;
    private Integer sort;

    public TreeNode() {
        this.children = new ArrayList<>();
    }

    public TreeNode(Long id, Long parentId, String name, Integer sort) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.sort = sort;
        this.children = new ArrayList<>();
    }
}