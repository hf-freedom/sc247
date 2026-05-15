package com.secondhand.swap.entity;

import com.secondhand.swap.enums.DisputeStatus;
import com.secondhand.swap.enums.DisputeType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Dispute {
    private String id;
    private String orderId;
    private String complainantId;
    private String complainantName;
    private String respondentId;
    private String respondentName;
    private DisputeType type;
    private DisputeStatus status;
    private String description;
    private String evidence;
    private String handlerId;
    private String handlerName;
    private String handleResult;
    private BigDecimal deductAmount;
    private LocalDateTime deadline;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime resolveTime;

    public Dispute() {
        this.status = DisputeStatus.PENDING;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}
