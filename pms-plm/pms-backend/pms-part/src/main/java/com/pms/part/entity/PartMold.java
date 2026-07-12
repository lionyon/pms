package com.pms.part.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_part_mold")
public class PartMold extends BaseEntity {
    private Long partId;
    private Long moldId;
    private String moldCode;
    private String moldName;
    private String moldType;
    private Integer cavityCount;
    private String material;
    private String supplier;
    private LocalDate manufactureDate;
    private String status;
    private String remark;
}