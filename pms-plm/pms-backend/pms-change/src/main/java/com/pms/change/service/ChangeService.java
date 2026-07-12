package com.pms.change.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.change.dto.*;
import com.pms.change.vo.ChangeVO;

public interface ChangeService {

    Page<ChangeVO> page(ChangeQueryDTO dto);

    ChangeVO getById(Long id);

    ChangeVO create(ChangeCreateDTO dto);

    ChangeVO update(ChangeUpdateDTO dto);

    void delete(Long id);

    void startProcess(Long changeId);

    void approve(ApprovalDTO dto);

    void cancel(Long changeId);

    void implement(Long changeId, String implementResult);

    void revoke(Long changeId);
}