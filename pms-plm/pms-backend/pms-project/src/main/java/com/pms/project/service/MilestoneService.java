package com.pms.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.project.dto.MilestoneDTO;
import com.pms.project.entity.Milestone;
import com.pms.project.vo.MilestoneStatVO;
import com.pms.project.vo.MilestoneVO;

import java.util.List;

public interface MilestoneService extends IService<Milestone> {
    MilestoneVO create(MilestoneDTO dto);
    MilestoneVO update(MilestoneDTO dto);
    void delete(Long id);
    MilestoneVO getById(Long id);
    List<MilestoneVO> listByProject(Long projectId);
    void batchInit(Long projectId);
    void updateStatus(Long id, String status);
    MilestoneStatVO getStat(Long projectId);
}