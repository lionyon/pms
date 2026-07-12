package com.pms.document.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.document.dto.*;
import com.pms.document.vo.DocumentVO;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    Page<DocumentVO> page(DocumentQueryDTO dto);

    DocumentVO getById(Long id);

    DocumentVO create(DocumentCreateDTO dto, MultipartFile file);

    DocumentVO update(DocumentUpdateDTO dto);

    void delete(Long id);

    void checkOut(Long documentId, String username);

    void checkIn(DocumentCheckInDTO dto, MultipartFile file);

    void approve(Long documentId, String approver, String result, String comment);

    void share(DocumentShareDTO dto);

    void logAccess(Long documentId, String accessType, String accessBy);

    String getPreviewUrl(Long documentId);

    Page<DocumentVO> search(String keyword, Integer pageNum, Integer pageSize);
}