package com.pms.change.dto;

import lombok.Data;

@Data
public class ChangeAffectedItemDTO {

    private String affectedType;
    private String affectedCode;
    private String affectedName;
    private String affectLevel;
    private String beforeValue;
    private String afterValue;
}