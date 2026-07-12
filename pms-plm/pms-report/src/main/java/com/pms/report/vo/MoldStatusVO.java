package com.pms.report.vo;

import lombok.Data;

@Data
public class MoldStatusVO {
    private Integer total;
    private Integer design;
    private Integer manufacturing;
    private Integer trial;
    private Integer completed;
    private Integer abnormal;
}
