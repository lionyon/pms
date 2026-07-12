package com.pms.supplier.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_outsource_delivery_tracking")
public class OutsourceDeliveryTracking {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;
    private String trackingCode;
    private LocalDate trackingDate;
    private String status;
    private String location;
    private String carrier;
    private String trackingNumber;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}