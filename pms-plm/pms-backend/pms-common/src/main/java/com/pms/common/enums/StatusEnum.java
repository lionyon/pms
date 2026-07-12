package com.pms.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatusEnum {

    ENABLE(0, "启用"),
    DISABLE(1, "禁用");

    private final int code;
    private final String desc;
}