package com.pms.mold.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.mold.dto.*;
import com.pms.mold.vo.MoldVO;

public interface MoldService {

    Page<MoldVO> page(MoldQueryDTO dto);

    MoldVO getById(Long id);

    MoldVO create(MoldCreateDTO dto);

    MoldVO update(MoldUpdateDTO dto);

    void delete(Long id);

    void lifecycleTransition(MoldLifecycleDTO dto);

    void addMaintenance(MoldMaintenanceDTO dto);

    void addTrial(MoldTrialDTO dto);

    void completeMaintenance(Long maintenanceId);

    void updateShotCount(Long moldId, Integer shotCount);
}