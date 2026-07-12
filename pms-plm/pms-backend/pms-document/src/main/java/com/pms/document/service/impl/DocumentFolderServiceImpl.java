package com.pms.document.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pms.document.entity.Document;
import com.pms.document.entity.DocumentFolder;
import com.pms.document.mapper.DocumentFolderMapper;
import com.pms.document.mapper.DocumentMapper;
import com.pms.document.service.DocumentFolderService;
import com.pms.document.vo.DocumentTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentFolderServiceImpl implements DocumentFolderService {

    private final DocumentFolderMapper documentFolderMapper;
    private final DocumentMapper documentMapper;

    @Override
    public List<DocumentFolder> listByParentId(Long parentId) {
        return documentFolderMapper.selectList(
                new LambdaQueryWrapper<DocumentFolder>()
                        .eq(parentId != null, DocumentFolder::getParentId, parentId)
                        .orderByAsc(DocumentFolder::getSortOrder));
    }

    @Override
    public DocumentFolder getById(Long id) {
        return documentFolderMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DocumentFolder create(DocumentFolder folder) {
        documentFolderMapper.insert(folder);
        log.info("创建文件夹: {}", folder.getFolderName());
        return folder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DocumentFolder update(DocumentFolder folder) {
        DocumentFolder existing = documentFolderMapper.selectById(folder.getId());
        if (existing == null) {
            throw new RuntimeException("文件夹不存在");
        }
        documentFolderMapper.updateById(folder);
        log.info("更新文件夹: {}", folder.getFolderName());
        return folder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        DocumentFolder folder = documentFolderMapper.selectById(id);
        if (folder == null) {
            throw new RuntimeException("文件夹不存在");
        }
        // Check if folder has children
        Long childCount = documentFolderMapper.selectCount(
                new LambdaQueryWrapper<DocumentFolder>().eq(DocumentFolder::getParentId, id));
        if (childCount > 0) {
            throw new RuntimeException("文件夹不为空，请先删除子文件夹");
        }
        documentFolderMapper.deleteById(id);
        log.info("删除文件夹: {}", folder.getFolderName());
    }

    @Override
    public DocumentTreeVO getTree() {
        List<DocumentFolder> allFolders = documentFolderMapper.selectList(
                new LambdaQueryWrapper<DocumentFolder>().orderByAsc(DocumentFolder::getSortOrder));
        return buildTree(null, allFolders);
    }

    private DocumentTreeVO buildTree(Long parentId, List<DocumentFolder> allFolders) {
        DocumentTreeVO root = new DocumentTreeVO();
        root.setChildren(new ArrayList<>());

        List<DocumentFolder> children = allFolders.stream()
                .filter(f -> (parentId == null && f.getParentId() == null)
                        || (parentId != null && parentId.equals(f.getParentId())))
                .collect(Collectors.toList());

        for (DocumentFolder folder : children) {
            DocumentTreeVO node = new DocumentTreeVO();
            node.setId(folder.getId());
            node.setFolderName(folder.getFolderName());
            node.setParentId(folder.getParentId());
            node.setSortOrder(folder.getSortOrder());

            List<Document> docs = documentMapper.selectList(
                    new LambdaQueryWrapper<Document>().eq(Document::getFolderId, folder.getId()));
            node.setDocuments(docs);

            DocumentTreeVO childTree = buildTree(folder.getId(), allFolders);
            node.setChildren(childTree.getChildren());

            root.getChildren().add(node);
        }

        return root;
    }
}