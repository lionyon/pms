package com.pms.common.utils;

import com.pms.common.model.TreeNode;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class TreeUtils {

    public static <T extends TreeNode<T>> List<T> buildTree(List<T> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<T>> parentMap = nodes.stream()
                .filter(n -> n.getParentId() != null)
                .collect(Collectors.groupingBy(TreeNode::getParentId));
        List<T> roots = nodes.stream()
                .filter(n -> n.getParentId() == null || n.getParentId() == 0L)
                .collect(Collectors.toList());
        for (T root : roots) {
            fillChildren(root, parentMap);
        }
        return roots;
    }

    private static <T extends TreeNode<T>> void fillChildren(T node, Map<Long, List<T>> parentMap) {
        List<T> children = parentMap.get(node.getId());
        if (children != null && !children.isEmpty()) {
            children.sort(Comparator.comparing(T::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
            node.setChildren(new ArrayList<>(children));
            for (T child : children) {
                fillChildren(child, parentMap);
            }
        }
    }

    public static <T extends TreeNode<T>> List<T> flatten(List<T> tree) {
        List<T> result = new ArrayList<>();
        if (tree == null || tree.isEmpty()) {
            return result;
        }
        for (T node : tree) {
            flattenNode(node, result);
        }
        return result;
    }

    private static <T extends TreeNode<T>> void flattenNode(T node, List<T> result) {
        if (node == null) {
            return;
        }
        result.add(node);
        if (node.getChildren() != null && !node.getChildren().isEmpty()) {
            for (T child : node.getChildren()) {
                flattenNode(child, result);
            }
        }
    }
}