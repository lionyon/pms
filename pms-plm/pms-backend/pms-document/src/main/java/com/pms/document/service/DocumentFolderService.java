package com.pms.document.service;

import com.pms.document.entity.DocumentFolder;
import com.pms.document.vo.DocumentTreeVO;

import java.util.List;

public interface DocumentFolderService {

    List<DocumentFolder> listByParentId(Long parentId);

    DocumentFolder getById(Long id);

    DocumentFolder create(DocumentFolder folder);

    DocumentFolder update(DocumentFolder folder);

    void delete(Long id);

    DocumentTreeVO getTree();
}