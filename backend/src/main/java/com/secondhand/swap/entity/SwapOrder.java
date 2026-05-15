package com.secondhand.swap.entity;

import com.secondhand.swap.enums.SwapOrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SwapOrder {
    private String id;
    private String orderNo;
    private String initiatorId;
    private String initiatorName;
    private String initiatorItemId;
    private String initiatorItemName;
    private String counterpartId;
    private String counterpartName;
    private String counterpartItemId;
    private String counterpartItemName;
    private BigDecimal initiatorDeposit;
    private BigDecimal counterpartDeposit;
    private SwapOrderStatus status;
    private String logisticsId;
    private String disputeId;
    private String remark;
    private LocalDateTime confirmDeadline;
    private LocalDateTime shipDeadline;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime completeTime;

    public SwapOrder() {
        this.status = SwapOrderStatus.PENDING_MATCH;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}
