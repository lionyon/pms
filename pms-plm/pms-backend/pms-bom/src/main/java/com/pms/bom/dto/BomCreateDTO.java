package com.pms.bom.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BomCreateDTO {
    @NotBlank(message = "BOM名称不能为空")
    private String bomName;
    private String bomType;
    @NotNull(message = "产品ID不能为空")
    private Long productId;
    private String productCode;
    private String productName;
    private String remark;
    private List<BomItemDTO> items;
}