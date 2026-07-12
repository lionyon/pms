package com.pms.document.vo;

import com.pms.document.entity.Document;
import lombok.Data;

import java.util.List;

@Data
public class DocumentTreeVO {

    private Long id;
    private String folderName;
    private Long parentId;
    private Integer sortOrder;
    private List<DocumentTreeVO> children;
    private List<Document> documents;
}