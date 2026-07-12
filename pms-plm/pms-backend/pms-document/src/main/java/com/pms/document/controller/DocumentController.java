package com.pms.document.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.document.dto.*;
import com.pms.document.entity.DocumentFolder;
import com.pms.document.service.DocumentFolderService;
import com.pms.document.service.DocumentService;
import com.pms.document.vo.DocumentTreeVO;
import com.pms.document.vo.DocumentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/document")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentFolderService documentFolderService;

    @GetMapping("/page")
    public Page<DocumentVO> page(@Valid DocumentQueryDTO dto) {
        return documentService.page(dto);
    }

    @GetMapping("/{id}")
    public DocumentVO getById(@PathVariable Long id) {
        return documentService.getById(id);
    }

    @PostMapping
    public DocumentVO create(@Valid DocumentCreateDTO dto, @RequestParam(required = false) MultipartFile file) {
        return documentService.create(dto, file);
    }

    @PutMapping
    public DocumentVO update(@Valid @RequestBody DocumentUpdateDTO dto) {
        return documentService.update(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        documentService.delete(id);
    }

    @PostMapping("/{documentId}/check-out")
    public void checkOut(@PathVariable Long documentId, @RequestParam String username) {
        documentService.checkOut(documentId, username);
    }

    @PostMapping("/check-in")
    public void checkIn(@Valid DocumentCheckInDTO dto, @RequestParam(required = false) MultipartFile file) {
        documentService.checkIn(dto, file);
    }

    @PostMapping("/{documentId}/approve")
    public void approve(@PathVariable Long documentId,
                        @RequestParam String approver,
                        @RequestParam String result,
                        @RequestParam(required = false) String comment) {
        documentService.approve(documentId, approver, result, comment);
    }

    @PostMapping("/share")
    public void share(@Valid @RequestBody DocumentShareDTO dto) {
        documentService.share(dto);
    }

    @PostMapping("/{documentId}/access")
    public void logAccess(@PathVariable Long documentId,
                          @RequestParam String accessType,
                          @RequestParam String accessBy) {
        documentService.logAccess(documentId, accessType, accessBy);
    }

    @GetMapping("/{documentId}/preview")
    public String getPreviewUrl(@PathVariable Long documentId) {
        return documentService.getPreviewUrl(documentId);
    }

    @GetMapping("/search")
    public Page<DocumentVO> search(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return documentService.search(keyword, pageNum, pageSize);
    }

    @GetMapping("/folder/list")
    public List<DocumentFolder> listFolders(@RequestParam(required = false) Long parentId) {
        return documentFolderService.listByParentId(parentId);
    }

    @GetMapping("/folder/{id}")
    public DocumentFolder getFolderById(@PathVariable Long id) {
        return documentFolderService.getById(id);
    }

    @PostMapping("/folder")
    public DocumentFolder createFolder(@RequestBody DocumentFolder folder) {
        return documentFolderService.create(folder);
    }

    @PutMapping("/folder")
    public DocumentFolder updateFolder(@RequestBody DocumentFolder folder) {
        return documentFolderService.update(folder);
    }

    @DeleteMapping("/folder/{id}")
    public void deleteFolder(@PathVariable Long id) {
        documentFolderService.delete(id);
    }

    @GetMapping("/folder/tree")
    public DocumentTreeVO getFolderTree() {
        return documentFolderService.getTree();
    }
}