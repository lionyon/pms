package com.pms.bom.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class BomCompareDTO {
    @NotNull(message = "源BOM ID不能为空")
    private Long sourceBomId;
    @NotNull(message = "目标BOM ID不能为空")
    private Long targetBomId;
}