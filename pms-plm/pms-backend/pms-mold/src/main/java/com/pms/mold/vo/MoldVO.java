package com.pms.mold.vo;

import com.pms.mold.entity.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MoldVO {

    private Long id;
    private String moldCode;
    private String moldName;
    private String moldType;
    private String specification;
    private String material;
    private Integer cavityCount;
    private String lifecycleStatus;
    private Integer lifecycleStage;
    private BigDecimal moldCost;
    private String manufacturer;
    private LocalDate manufactureDate;
    private LocalDate acceptanceDate;
    private LocalDate scrapDate;
    private Integer designedShotCount;
    private Integer currentShotCount;
    private Integer maintenanceCycle;
    private String location;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<MoldProject> projects;
    private List<MoldProduct> products;
    private List<MoldPart> parts;
    private List<MoldMaintenance> maintenances;
    private List<MoldTrial> trials;
    private List<MoldLifecycleLog> lifecycleLogs;
}