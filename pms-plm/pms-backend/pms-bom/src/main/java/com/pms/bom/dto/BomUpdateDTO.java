package com.pms.bom.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class BomUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
    private String bomName;
    private String status;
    private String remark;
    private List<BomItemDTO> items;
}