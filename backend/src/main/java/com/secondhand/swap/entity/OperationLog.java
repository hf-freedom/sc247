package com.secondhand.swap.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLog {
    private String id;
    private String targetType;
    private String targetId;
    private String operatorId;
    private String operatorName;
    private String operation;
    private String beforeStatus;
    private String afterStatus;
    private String remark;
    private LocalDateTime createTime;

    public OperationLog() {
        this.createTime = LocalDateTime.now();
    }
}
