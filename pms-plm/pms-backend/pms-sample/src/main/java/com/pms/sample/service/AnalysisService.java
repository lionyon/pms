package com.pms.sample.service;

import com.pms.sample.dto.AnalysisCompareDTO;
import com.pms.sample.dto.AnalysisRequestDTO;
import com.pms.sample.vo.AnalysisReportVO;
import com.pms.sample.vo.AnalysisResultVO;
import com.pms.sample.vo.DimensionCompareVO;

import java.util.List;

public interface AnalysisService {
    AnalysisResultVO fullCompare(AnalysisRequestDTO dto);
    AnalysisResultVO baseCompare(AnalysisRequestDTO dto);
    List<DimensionCompareVO> pairwiseCompare(AnalysisCompareDTO dto);
    AnalysisReportVO generateReport(Long analysisId);
    AnalysisReportVO getReport(Long reportId);
    List<AnalysisReportVO> listReports();
    void deleteReport(Long reportId);
}