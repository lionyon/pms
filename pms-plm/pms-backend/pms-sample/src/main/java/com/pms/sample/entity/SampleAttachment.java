package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_sample_attachment")
public class SampleAttachment extends BaseEntity {
    private Long sampleId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String remark;
}