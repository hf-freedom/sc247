package com.secondhand.swap.entity;

import com.secondhand.swap.enums.LogisticsStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Logistics {
    private String id;
    private String orderId;
    private String senderId;
    private String senderName;
    private String receiverId;
    private String receiverName;
    private String trackingNo;
    private String courierCompany;
    private LogisticsStatus status;
    private String remark;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Logistics() {
        this.status = LogisticsStatus.PENDING_SHIP;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}
