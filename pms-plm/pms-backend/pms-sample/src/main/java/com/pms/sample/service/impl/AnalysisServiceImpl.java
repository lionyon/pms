package com.pms.sample.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pms.common.exception.BusinessException;
import com.pms.sample.dto.AnalysisCompareDTO;
import com.pms.sample.dto.AnalysisRequestDTO;
import com.pms.sample.entity.AnalysisConfig;
import com.pms.sample.entity.AnalysisReport;
import com.pms.sample.entity.AnalysisResult;
import com.pms.sample.entity.Sample;
import com.pms.sample.mapper.AnalysisReportMapper;
import com.pms.sample.mapper.AnalysisResultMapper;
import com.pms.sample.mapper.SampleMapper;
import com.pms.sample.service.AnalysisConfigService;
import com.pms.sample.service.AnalysisService;
import com.pms.sample.vo.AnalysisReportVO;
import com.pms.sample.vo.AnalysisResultVO;
import com.pms.sample.vo.DimensionCompareVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {

    private final SampleMapper sampleMapper;
    private final AnalysisResultMapper analysisResultMapper;
    private final AnalysisReportMapper analysisReportMapper;
    private final AnalysisConfigService analysisConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AnalysisResultVO fullCompare(AnalysisRequestDTO dto) {
        List<Sample> samples = getSamples(dto.getSampleIds());
        if (samples.size() < 2) {
            throw new BusinessException("全量对比至少需要2个样件");
        }
        AnalysisConfig config = getConfig(dto.getConfigId());
        AnalysisReport report = createReport(dto, config, samples.size(), "FULL");

        List<AnalysisResult> results = new ArrayList<>();
        List<DimensionCompareVO> compares = new ArrayList<>();

        for (int i = 0; i < samples.size(); i++) {
            for (int j = i + 1; j < samples.size(); j++) {
                DimensionCompareVO compare = computeDeltaE(samples.get(i), samples.get(j), config);
                compares.add(compare);
            }
        }

        // Union-find grouping
        int n = samples.size();
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                DimensionCompareVO c = computeDeltaE(samples.get(i), samples.get(j), config);
                if (c.isPass()) {
                    union(parent, i, j);
                }
            }
        }

        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            groups.computeIfAbsent(root, k -> new ArrayList<>()).add(i);
        }

        Long groupIdCounter = 1L;
        for (Map.Entry<Integer, List<Integer>> entry : groups.entrySet()) {
            Long groupId = groupIdCounter++;
            for (int idx : entry.getValue()) {
                Sample s = samples.get(idx);
                DimensionCompareVO cmp = computeDeltaE(s, samples.get(0), config);
                AnalysisResult result = new AnalysisResult();
                result.setAnalysisId(report.getId());
                result.setSampleId(s.getId());
                result.setSampleCode(s.getSampleCode());
                result.setSampleName(s.getSampleName());
                result.setLabL(s.getLabL());
                result.setLabA(s.getLabA());
                result.setLabB(s.getLabB());
                result.setDeltaL(cmp.getDeltaL());
                result.setDeltaA(cmp.getDeltaA());
                result.setDeltaB(cmp.getDeltaB());
                result.setDeltaE(cmp.getDeltaE());
                result.setResult(cmp.isPass() ? "PASS" : "FAIL");
                result.setGroupId(groupId);
                results.add(result);
            }
        }

        analysisResultMapper.insertBatch(results);
        report.setTotalGroups(groups.size());
        report.setResultSummary(generateSummary(results, groups.size()));
        analysisReportMapper.updateById(report);

        return buildFullResult(report, results, groups, samples);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AnalysisResultVO baseCompare(AnalysisRequestDTO dto) {
        if (dto.getBaseSampleId() == null) {
            throw new BusinessException("基准样件ID不能为空");
        }
        List<Sample> samples = getSamples(dto.getSampleIds());
        Sample baseSample = sampleMapper.selectById(dto.getBaseSampleId());
        if (baseSample == null) {
            throw new BusinessException("基准样件不存在");
        }
        AnalysisConfig config = getConfig(dto.getConfigId());
        AnalysisReport report = createReport(dto, config, samples.size(), "BASE");

        List<AnalysisResult> results = new ArrayList<>();
        Long groupId = 1L;
        for (Sample s : samples) {
            DimensionCompareVO cmp = computeDeltaE(s, baseSample, config);
            AnalysisResult result = new AnalysisResult();
            result.setAnalysisId(report.getId());
            result.setSampleId(s.getId());
            result.setSampleCode(s.getSampleCode());
            result.setSampleName(s.getSampleName());
            result.setLabL(s.getLabL());
            result.setLabA(s.getLabA());
            result.setLabB(s.getLabB());
            result.setDeltaL(cmp.getDeltaL());
            result.setDeltaA(cmp.getDeltaA());
            result.setDeltaB(cmp.getDeltaB());
            result.setDeltaE(cmp.getDeltaE());
            result.setResult(cmp.isPass() ? "PASS" : "FAIL");
            result.setGroupId(cmp.isPass() ? groupId : groupId + 1);
            results.add(result);
        }

        analysisResultMapper.insertBatch(results);
        report.setTotalGroups(2);
        report.setResultSummary(generateSummary(results, 2));
        analysisReportMapper.updateById(report);

        Map<Integer, List<Integer>> groups = new HashMap<>();
        List<Integer> passIdx = new ArrayList<>();
        List<Integer> failIdx = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            if ("PASS".equals(results.get(i).getResult())) {
                passIdx.add(i);
            } else {
                failIdx.add(i);
            }
        }
        groups.put(0, passIdx);
        groups.put(1, failIdx);

        return buildFullResult(report, results, groups, samples);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<DimensionCompareVO> pairwiseCompare(AnalysisCompareDTO dto) {
        List<Sample> samples = getSamples(dto.getSampleIds());
        if (samples.size() < 2) {
            throw new BusinessException("两两对比至少需要2个样件");
        }
        AnalysisConfig config = getConfig(dto.getConfigId());
        List<DimensionCompareVO> results = new ArrayList<>();
        for (int i = 0; i < samples.size(); i++) {
            for (int j = i + 1; j < samples.size(); j++) {
                results.add(computeDeltaE(samples.get(i), samples.get(j), config));
            }
        }
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AnalysisReportVO generateReport(Long analysisId) {
        AnalysisReport report = analysisReportMapper.selectById(analysisId);
        if (report == null) {
            throw new BusinessException("分析记录不存在");
        }
        report.setStatus("GENERATED");
        report.setAnalysisTime(LocalDateTime.now());
        analysisReportMapper.updateById(report);
        return toReportVO(report);
    }

    @Override
    public AnalysisReportVO getReport(Long reportId) {
        AnalysisReport report = analysisReportMapper.selectById(reportId);
        return report == null ? null : toReportVO(report);
    }

    @Override
    public List<AnalysisReportVO> listReports() {
        return analysisReportMapper.selectList(
                new LambdaQueryWrapper<AnalysisReport>().orderByDesc(AnalysisReport::getCreateTime))
                .stream().map(this::toReportVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(Long reportId) {
        AnalysisReport report = analysisReportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException("报告不存在");
        }
        analysisResultMapper.delete(new LambdaQueryWrapper<AnalysisResult>().eq(AnalysisResult::getAnalysisId, reportId));
        analysisReportMapper.deleteById(reportId);
        log.info("Deleted report: {}", reportId);
    }

    // ========== Core Algorithm ==========

    /**
     * LAB ΔE color difference formula (CIE76)
     * ΔE = sqrt(ΔL² + ΔA² + ΔB²)
     */
    private DimensionCompareVO computeDeltaE(Sample s1, Sample s2, AnalysisConfig config) {
        BigDecimal l1 = nullSafe(s1.getLabL());
        BigDecimal a1 = nullSafe(s1.getLabA());
        BigDecimal b1 = nullSafe(s1.getLabB());
        BigDecimal l2 = nullSafe(s2.getLabL());
        BigDecimal a2 = nullSafe(s2.getLabA());
        BigDecimal b2 = nullSafe(s2.getLabB());

        BigDecimal deltaL = l1.subtract(l2).abs();
        BigDecimal deltaA = a1.subtract(a2).abs();
        BigDecimal deltaB = b1.subtract(b2).abs();

        BigDecimal deltaE = BigDecimal.valueOf(Math.sqrt(
                deltaL.pow(2).add(deltaA.pow(2)).add(deltaB.pow(2)).doubleValue()
        )).setScale(4, RoundingMode.HALF_UP);

        boolean pass = true;
        if (config != null) {
            if (config.getToleranceDeltaE() != null && deltaE.compareTo(config.getToleranceDeltaE()) > 0) pass = false;
            if (config.getToleranceL() != null && deltaL.compareTo(config.getToleranceL()) > 0) pass = false;
            if (config.getToleranceA() != null && deltaA.compareTo(config.getToleranceA()) > 0) pass = false;
            if (config.getToleranceB() != null && deltaB.compareTo(config.getToleranceB()) > 0) pass = false;
        }

        DimensionCompareVO vo = new DimensionCompareVO();
        vo.setSampleId1(s1.getId());
        vo.setSampleCode1(s1.getSampleCode());
        vo.setSampleName1(s1.getSampleName());
        vo.setSampleId2(s2.getId());
        vo.setSampleCode2(s2.getSampleCode());
        vo.setSampleName2(s2.getSampleName());
        vo.setDeltaL(deltaL);
        vo.setDeltaA(deltaA);
        vo.setDeltaB(deltaB);
        vo.setDeltaE(deltaE);
        vo.setResult(pass ? "PASS" : "FAIL");
        vo.setPass(pass);
        return vo;
    }

    // ========== Union-Find ==========

    private int find(int[] parent, int x) {
        if (parent[x] != x) {
            parent[x] = find(parent, parent[x]);
        }
        return parent[x];
    }

    private void union(int[] parent, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra != rb) {
            parent[ra] = rb;
        }
    }

    // ========== Helper Methods ==========

    private List<Sample> getSamples(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("样件ID列表不能为空");
        }
        List<Sample> samples = sampleMapper.selectBatchIds(ids);
        if (samples.isEmpty()) {
            throw new BusinessException("未找到有效样件");
        }
        return samples;
    }

    private AnalysisConfig getConfig(Long configId) {
        if (configId == null) {
            return null;
        }
        return analysisConfigService.getById(configId);
    }

    private AnalysisReport createReport(AnalysisRequestDTO dto, AnalysisConfig config, int totalSamples, String type) {
        AnalysisReport report = new AnalysisReport();
        report.setReportCode("RP" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int)(Math.random() * 10000)));
        report.setReportName("分析报告_" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN));
        report.setAnalysisType(type);
        if (config != null) {
            report.setConfigId(config.getId());
            report.setConfigName(config.getConfigName());
        }
        report.setTotalSamples(totalSamples);
        report.setStatus("ANALYZING");
        analysisReportMapper.insert(report);
        return report;
    }

    private String generateSummary(List<AnalysisResult> results, int totalGroups) {
        long passCount = results.stream().filter(r -> "PASS".equals(r.getResult())).count();
        long failCount = results.size() - passCount;
        return String.format("总样件数: %d, 合格: %d, 不合格: %d, 分组数: %d", results.size(), passCount, failCount, totalGroups);
    }

    private AnalysisResultVO buildFullResult(AnalysisReport report, List<AnalysisResult> results, Map<Integer, List<Integer>> groups, List<Sample> samples) {
        AnalysisResultVO vo = new AnalysisResultVO();
        vo.setAnalysisId(report.getId());
        vo.setAnalysisType(report.getAnalysisType());
        vo.setConfigName(report.getConfigName());
        vo.setTotalSamples(report.getTotalSamples());
        vo.setTotalGroups(report.getTotalGroups());
        vo.setReportCode(report.getReportCode());

        List<AnalysisResultVO.SampleResult> sampleResults = results.stream().map(r -> {
            AnalysisResultVO.SampleResult sr = new AnalysisResultVO.SampleResult();
            BeanUtil.copyProperties(r, sr);
            return sr;
        }).collect(Collectors.toList());
        vo.setResults(sampleResults);

        List<AnalysisResultVO.GroupResult> groupResults = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> entry : groups.entrySet()) {
            AnalysisResultVO.GroupResult gr = new AnalysisResultVO.GroupResult();
            gr.setGroupId((long) entry.getKey());
            List<Integer> indices = entry.getValue();
            gr.setSampleIds(indices.stream().map(i -> samples.get(i).getId()).collect(Collectors.toList()));
            gr.setSampleCodes(indices.stream().map(i -> samples.get(i).getSampleCode()).collect(Collectors.toList()));
            gr.setCount(indices.size());
            groupResults.add(gr);
        }
        vo.setGroups(groupResults);
        return vo;
    }

    private AnalysisReportVO toReportVO(AnalysisReport report) {
        return BeanUtil.copyProperties(report, AnalysisReportVO.class);
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}