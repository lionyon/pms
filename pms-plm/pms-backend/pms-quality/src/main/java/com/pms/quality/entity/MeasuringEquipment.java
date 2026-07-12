package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_measuring_equipment")
public class MeasuringEquipment {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private String model;
    private String manufacturer;
    private String serialNumber;
    private String accuracy;
    private String range_;
    private String location;
    private String status;
    private LocalDate lastCalibrationDate;
    private LocalDate nextCalibrationDate;
    private Integer calibrationCycle;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}