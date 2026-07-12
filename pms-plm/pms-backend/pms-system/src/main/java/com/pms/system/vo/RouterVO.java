package com.pms.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class RouterVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String path;
    private String component;
    private String redirect;
    private Boolean alwaysShow;
    private Boolean hidden;
    private Meta meta;
    private List<RouterVO> children = new ArrayList<>();

    @Data
    public static class Meta implements Serializable {
        private static final long serialVersionUID = 1L;
        private String title;
        private String icon;
        private Boolean noCache;
        private String link;
    }
}