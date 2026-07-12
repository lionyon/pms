package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_milestone")
public class Milestone extends BaseEntity {
    private Long projectId;
    private String milestoneCode;
    private String milestoneName;
    private String milestoneType;
    private Integer seqNo;
    private LocalDate plannedDate;
    private LocalDate actualDate;
    private String status;
    private String remark;
}