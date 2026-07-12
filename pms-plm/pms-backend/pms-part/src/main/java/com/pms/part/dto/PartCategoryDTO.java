package com.pms.part.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PartCategoryDTO {
    private Long id;
    private Long parentId;
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;
    private String categoryCode;
    private Integer sortOrder;
    private String remark;
}