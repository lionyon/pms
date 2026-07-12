package com.pms.document.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.document.dto.*;
import com.pms.document.entity.*;
import com.pms.document.mapper.*;
import com.pms.document.service.DocumentService;
import com.pms.document.vo.DocumentVO;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;
    private final DocumentVersionMapper documentVersionMapper;
    private final DocumentApprovalMapper documentApprovalMapper;
    private final DocumentAccessLogMapper documentAccessLogMapper;
    private final DocumentShareMapper documentShareMapper;
    private final MinioClient minioClient;

    @Value("${minio.bucket:documents}")
    private String bucket;

    @Override
    public Page<DocumentVO> page(DocumentQueryDTO dto) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getDocCode())) {
            wrapper.like(Document::getDocCode, dto.getDocCode());
        }
        if (StringUtils.hasText(dto.getDocName())) {
            wrapper.like(Document::getDocName, dto.getDocName());
        }
        if (StringUtils.hasText(dto.getDocType())) {
            wrapper.eq(Document::getDocType, dto.getDocType());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(Document::getStatus, dto.getStatus());
        }
        if (dto.getFolderId() != null) {
            wrapper.eq(Document::getFolderId, dto.getFolderId());
        }
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w.like(Document::getDocName, dto.getKeyword())
                    .or().like(Document::getDescription, dto.getKeyword())
                    .or().like(Document::getTags, dto.getKeyword()));
        }
        wrapper.orderByDesc(Document::getCreateTime);

        Page<Document> page = documentMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        Page<DocumentVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public DocumentVO getById(Long id) {
        Document doc = documentMapper.selectById(id);
        if (doc == null) return null;
        return toVO(doc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DocumentVO create(DocumentCreateDTO dto, MultipartFile file) {
        Document doc = new Document();
        BeanUtil.copyProperties(dto, doc);
        doc.setDocCode("DOC-" + System.currentTimeMillis());
        doc.setStatus("DRAFT");
        doc.setCurrentVersion("1.0");
        doc.setIsCheckedOut(false);

        if (file != null && !file.isEmpty()) {
            uploadFile(doc, file);
        }

        documentMapper.insert(doc);

        // Create initial version
        if (file != null && !file.isEmpty()) {
            DocumentVersion version = new DocumentVersion();
            version.setDocumentId(doc.getId());
            version.setVersionNumber("1.0");
            version.setFilePath(doc.getFilePath());
            version.setFileSize(doc.getFileSize());
            version.setChangeDescription("初始版本");
            version.setCreatedBy(dto.getCreator());
            documentVersionMapper.insert(version);
        }

        log.info("创建文档: {}", doc.getDocCode());
        return toVO(doc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DocumentVO update(DocumentUpdateDTO dto) {
        Document doc = documentMapper.selectById(dto.getId());
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }
        BeanUtil.copyProperties(dto, doc);
        documentMapper.updateById(doc);
        log.info("更新文档: {}", doc.getDocCode());
        return toVO(doc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Document doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }
        documentMapper.deleteById(id);
        log.info("删除文档: {}", doc.getDocCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long documentId, String username) {
        Document doc = documentMapper.selectById(documentId);
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }
        if (Boolean.TRUE.equals(doc.getIsCheckedOut())) {
            throw new RuntimeException("文档已被检出: " + doc.getCheckedOutBy());
        }
        doc.setIsCheckedOut(true);
        doc.setCheckedOutBy(username);
        documentMapper.updateById(doc);
        log.info("检出文档: {} by {}", doc.getDocCode(), username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(DocumentCheckInDTO dto, MultipartFile file) {
        Document doc = documentMapper.selectById(dto.getDocumentId());
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }
        if (!Boolean.TRUE.equals(doc.getIsCheckedOut())) {
            throw new RuntimeException("文档未被检出");
        }

        if (file != null && !file.isEmpty()) {
            uploadFile(doc, file);
        }

        // Generate new version
        String newVersion = incrementVersion(doc.getCurrentVersion());
        doc.setCurrentVersion(newVersion);
        doc.setIsCheckedOut(false);
        doc.setCheckedOutBy(null);
        documentMapper.updateById(doc);

        DocumentVersion version = new DocumentVersion();
        version.setDocumentId(doc.getId());
        version.setVersionNumber(newVersion);
        version.setFilePath(doc.getFilePath());
        version.setFileSize(doc.getFileSize());
        version.setChangeDescription(dto.getChangeDescription());
        version.setCreatedBy(doc.getCheckedOutBy());
        documentVersionMapper.insert(version);

        log.info("检入文档: {} -> version: {}", doc.getDocCode(), newVersion);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long documentId, String approver, String result, String comment) {
        Document doc = documentMapper.selectById(documentId);
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }

        DocumentApproval approval = new DocumentApproval();
        approval.setDocumentId(documentId);
        approval.setApprover(approver);
        approval.setApproveResult(result);
        approval.setApproveComment(comment);
        approval.setApproveTime(LocalDateTime.now());
        documentApprovalMapper.insert(approval);

        if ("APPROVED".equals(result)) {
            doc.setStatus("PUBLISHED");
        } else {
            doc.setStatus("REJECTED");
        }
        documentMapper.updateById(doc);

        log.info("审批文档: {} -> {}", doc.getDocCode(), result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void share(DocumentShareDTO dto) {
        Document doc = documentMapper.selectById(dto.getDocumentId());
        if (doc == null) {
            throw new RuntimeException("文档不存在");
        }

        DocumentShare share = new DocumentShare();
        BeanUtil.copyProperties(dto, share);
        share.setSharedBy("system");
        share.setShareLink(IdUtil.fastSimpleUUID());
        documentShareMapper.insert(share);

        log.info("分享文档: {} -> {}", doc.getDocCode(), dto.getSharedTo());
    }

    @Override
    public void logAccess(Long documentId, String accessType, String accessBy) {
        DocumentAccessLog accessLog = new DocumentAccessLog();
        accessLog.setDocumentId(documentId);
        accessLog.setAccessType(accessType);
        accessLog.setAccessBy(accessBy);
        accessLog.setIpAddress("127.0.0.1");
        documentAccessLogMapper.insert(accessLog);
    }

    @Override
    public String getPreviewUrl(Long documentId) {
        Document doc = documentMapper.selectById(documentId);
        if (doc == null || doc.getMinioObjectName() == null) {
            return null;
        }
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(doc.getMinioObjectName())
                            .expiry(1, TimeUnit.HOURS)
                            .build());
        } catch (Exception e) {
            log.error("获取预览URL失败", e);
            return null;
        }
    }

    @Override
    public Page<DocumentVO> search(String keyword, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Document::getDocName, keyword)
                    .or().like(Document::getDescription, keyword)
                    .or().like(Document::getTags, keyword));
        }
        wrapper.orderByDesc(Document::getCreateTime);
        Page<Document> page = documentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<DocumentVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    private void uploadFile(Document doc, MultipartFile file) {
        try {
            String objectName = doc.getDocCode() + "/" + file.getOriginalFilename();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());

            doc.setFileType(getFileExtension(file.getOriginalFilename()));
            doc.setFileSize(file.getSize());
            doc.setMinioBucket(bucket);
            doc.setMinioObjectName(objectName);
            doc.setFilePath(objectName);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int idx = fileName.lastIndexOf('.');
        return idx > 0 ? fileName.substring(idx + 1) : "";
    }

    private String incrementVersion(String version) {
        String[] parts = version.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        return major + "." + (minor + 1);
    }

    private DocumentVO toVO(Document doc) {
        DocumentVO vo = new DocumentVO();
        BeanUtil.copyProperties(doc, vo);

        List<DocumentVersion> versions = documentVersionMapper.selectList(
                new LambdaQueryWrapper<DocumentVersion>().eq(DocumentVersion::getDocumentId, doc.getId())
                        .orderByDesc(DocumentVersion::getCreateTime));
        vo.setVersions(versions);

        List<DocumentApproval> approvals = documentApprovalMapper.selectList(
                new LambdaQueryWrapper<DocumentApproval>().eq(DocumentApproval::getDocumentId, doc.getId())
                        .orderByDesc(DocumentApproval::getApproveTime));
        vo.setApprovals(approvals);

        return vo;
    }
}