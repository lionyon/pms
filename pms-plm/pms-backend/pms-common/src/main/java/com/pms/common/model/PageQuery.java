package com.pms.common.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private long pageNum = 1;
    private long pageSize = 10;
}