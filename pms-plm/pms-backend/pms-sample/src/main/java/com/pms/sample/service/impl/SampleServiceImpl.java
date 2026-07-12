package com.pms.sample.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.sample.dto.SampleCreateDTO;
import com.pms.sample.dto.SampleQueryDTO;
import com.pms.sample.dto.SampleUpdateDTO;
import com.pms.sample.entity.Sample;
import com.pms.sample.entity.SampleAttachment;
import com.pms.sample.mapper.SampleAttachmentMapper;
import com.pms.sample.mapper.SampleMapper;
import com.pms.sample.service.SampleService;
import com.pms.sample.vo.SampleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SampleServiceImpl extends ServiceImpl<SampleMapper, Sample> implements SampleService {

    private final SampleAttachmentMapper sampleAttachmentMapper;

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024L;
    private static final Set<String> ALLOWED_FILE_TYPES = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "pdf", "doc", "docx", "xls", "xlsx", "zip", "rar"
    ));
    private static final int BATCH_MAX_SIZE = 1000;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SampleVO create(SampleCreateDTO dto) {
        Sample sample = BeanUtil.copyProperties(dto, Sample.class);
        sample.setSampleCode(generateCode());
        if (StrUtil.isBlank(sample.getStatus())) {
            sample.setStatus("NEW");
        }
        save(sample);
        log.info("Created sample: {}", sample.getSampleCode());
        return toVO(sample);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SampleVO update(SampleUpdateDTO dto) {
        Sample sample = getById(dto.getId());
        if (sample == null) {
            throw new BusinessException("样件不存在");
        }
        BeanUtil.copyProperties(dto, sample, "id", "sampleCode", "createTime", "createBy", "deleted");
        updateById(sample);
        log.info("Updated sample: {}", sample.getSampleCode());
        return toVO(sample);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Sample sample = getById(id);
        if (sample == null) {
            throw new BusinessException("样件不存在");
        }
        removeById(id);
        sampleAttachmentMapper.delete(new LambdaQueryWrapper<SampleAttachment>().eq(SampleAttachment::getSampleId, id));
        log.info("Deleted sample: id={}", id);
    }

    @Override
    public SampleVO getById(Long id) {
        Sample sample = super.getById(id);
        if (sample == null) {
            return null;
        }
        return toVO(sample);
    }

    @Override
    public List<SampleVO> list(SampleQueryDTO dto) {
        LambdaQueryWrapper<Sample> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(dto.getSampleCode()), Sample::getSampleCode, dto.getSampleCode())
                .like(StrUtil.isNotBlank(dto.getSampleName()), Sample::getSampleName, dto.getSampleName())
                .eq(StrUtil.isNotBlank(dto.getSampleType()), Sample::getSampleType, dto.getSampleType())
                .eq(StrUtil.isNotBlank(dto.getMaterial()), Sample::getMaterial, dto.getMaterial())
                .eq(StrUtil.isNotBlank(dto.getStatus()), Sample::getStatus, dto.getStatus())
                .eq(dto.getProductId() != null, Sample::getProductId, dto.getProductId())
                .like(StrUtil.isNotBlank(dto.getSupplier()), Sample::getSupplier, dto.getSupplier())
                .ge(dto.getProducedDateStart() != null, Sample::getProducedDate, dto.getProducedDateStart())
                .le(dto.getProducedDateEnd() != null, Sample::getProducedDate, dto.getProducedDateEnd())
                .ge(dto.getReceivedDateStart() != null, Sample::getReceivedDate, dto.getReceivedDateStart())
                .le(dto.getReceivedDateEnd() != null, Sample::getReceivedDate, dto.getReceivedDateEnd())
                .orderByDesc(Sample::getCreateTime);

        Page<Sample> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, String status) {
        if (CollUtil.isEmpty(ids)) {
            throw new BusinessException("ID列表不能为空");
        }
        if (ids.size() > BATCH_MAX_SIZE) {
            throw new BusinessException("批量操作不能超过" + BATCH_MAX_SIZE + "条");
        }
        List<Sample> samples = listByIds(ids);
        if (CollUtil.isEmpty(samples)) {
            throw new BusinessException("未找到有效样件");
        }
        samples.forEach(s -> s.setStatus(status));
        updateBatchById(samples);
        log.info("Batch updated status: {} samples to {}", samples.size(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchImport(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("导入文件不能为空");
        }
        try {
            List<Sample> samples = new ArrayList<>();
            EasyExcel.read(file.getInputStream(), SampleCreateDTO.class, new ReadListener<SampleCreateDTO>() {
                @Override
                public void invoke(SampleCreateDTO dto, AnalysisContext context) {
                    Sample sample = BeanUtil.copyProperties(dto, Sample.class);
                    sample.setSampleCode(generateCode());
                    if (StrUtil.isBlank(sample.getStatus())) {
                        sample.setStatus("NEW");
                    }
                    samples.add(sample);
                }
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // done
                }
            }).sheet().doRead();
            if (samples.size() > BATCH_MAX_SIZE) {
                throw new BusinessException("批量导入不能超过" + BATCH_MAX_SIZE + "条");
            }
            saveBatch(samples);
            log.info("Batch imported: {} samples", samples.size());
        } catch (IOException e) {
            log.error("Import failed", e);
            throw new BusinessException("导入失败: " + e.getMessage());
        }
    }

    @Override
    public void batchExport(SampleQueryDTO dto, HttpServletResponse response) {
        try {
            List<Sample> samples = list(new LambdaQueryWrapper<Sample>()
                    .like(StrUtil.isNotBlank(dto.getSampleCode()), Sample::getSampleCode, dto.getSampleCode())
                    .like(StrUtil.isNotBlank(dto.getSampleName()), Sample::getSampleName, dto.getSampleName())
                    .eq(StrUtil.isNotBlank(dto.getStatus()), Sample::getStatus, dto.getStatus())
                    .orderByDesc(Sample::getCreateTime));
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("样件数据_" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN), "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), Sample.class).sheet("样件数据").doWrite(samples);
        } catch (IOException e) {
            log.error("Export failed", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过50MB");
        }
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new BusinessException("文件名不能为空");
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_FILE_TYPES.contains(ext)) {
            throw new BusinessException("不支持的文件类型: " + ext);
        }
        String newFileName = IdUtil.fastSimpleUUID() + "." + ext;
        // In production, upload to OSS/S3. Here return the path.
        String filePath = "/uploads/sample/" + newFileName;
        log.info("Uploaded file: {} -> {}", originalFilename, filePath);
        return filePath;
    }

    private SampleVO toVO(Sample sample) {
        SampleVO vo = BeanUtil.copyProperties(sample, SampleVO.class);
        List<SampleAttachment> attachments = sampleAttachmentMapper.selectList(
                new LambdaQueryWrapper<SampleAttachment>().eq(SampleAttachment::getSampleId, sample.getId()));
        if (CollUtil.isNotEmpty(attachments)) {
            vo.setAttachments(attachments.stream().map(a -> {
                SampleVO.SampleAttachment sa = new SampleVO.SampleAttachment();
                sa.setId(a.getId());
                sa.setFileName(a.getFileName());
                sa.setFilePath(a.getFilePath());
                sa.setFileSize(a.getFileSize());
                sa.setFileType(a.getFileType());
                return sa;
            }).collect(Collectors.toList()));
        }
        return vo;
    }

    private synchronized String generateCode() {
        return "SP" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int)(Math.random() * 10000));
    }
}