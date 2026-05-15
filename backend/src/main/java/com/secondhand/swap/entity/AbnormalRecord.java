package com.secondhand.swap.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AbnormalRecord {
    private String id;
    private String orderId;
    private String relatedType;
    private String relatedId;
    private String abnormalType;
    private String description;
    private String handlerId;
    private String handlerName;
    private Boolean resolved;
    private String resolveRemark;
    private LocalDateTime deadline;
    private LocalDateTime createTime;
    private LocalDateTime resolveTime;

    public AbnormalRecord() {
        this.resolved = false;
        this.createTime = LocalDateTime.now();
    }
}
