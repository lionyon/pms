package com.pms.quality.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.quality.dto.InspectionCreateDTO;
import com.pms.quality.dto.InspectionQueryDTO;
import com.pms.quality.vo.*;

public interface InspectionService {

    Page<IncomingInspectionVO> pageIncoming(InspectionQueryDTO dto);

    IncomingInspectionVO getIncomingById(Long id);

    IncomingInspectionVO createIncoming(InspectionCreateDTO dto);

    Page<TrialInspectionVO> pageTrial(InspectionQueryDTO dto);

    TrialInspectionVO getTrialById(Long id);

    TrialInspectionVO createTrial(InspectionCreateDTO dto);

    Page<AssemblyInspectionVO> pageAssembly(InspectionQueryDTO dto);

    AssemblyInspectionVO getAssemblyById(Long id);

    AssemblyInspectionVO createAssembly(InspectionCreateDTO dto);

    Page<OutgoingInspectionVO> pageOutgoing(InspectionQueryDTO dto);

    OutgoingInspectionVO getOutgoingById(Long id);

    OutgoingInspectionVO createOutgoing(InspectionCreateDTO dto);
}