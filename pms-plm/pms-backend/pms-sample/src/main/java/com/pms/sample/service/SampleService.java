package com.pms.sample.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.sample.dto.SampleCreateDTO;
import com.pms.sample.dto.SampleQueryDTO;
import com.pms.sample.dto.SampleUpdateDTO;
import com.pms.sample.entity.Sample;
import com.pms.sample.vo.SampleVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface SampleService extends IService<Sample> {
    SampleVO create(SampleCreateDTO dto);
    SampleVO update(SampleUpdateDTO dto);
    void delete(Long id);
    SampleVO getById(Long id);
    List<SampleVO> list(SampleQueryDTO dto);
    void batchUpdateStatus(List<Long> ids, String status);
    void batchImport(MultipartFile file);
    void batchExport(SampleQueryDTO dto, HttpServletResponse response);
    String upload(MultipartFile file);
}