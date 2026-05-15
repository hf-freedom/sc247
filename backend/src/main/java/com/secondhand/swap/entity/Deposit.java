package com.secondhand.swap.entity;

import com.secondhand.swap.enums.DepositStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Deposit {
    private String id;
    private String userId;
    private String userName;
    private BigDecimal amount;
    private BigDecimal frozenAmount;
    private BigDecimal occupiedAmount;
    private DepositStatus status;
    private String relatedOrderId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Deposit() {
        this.amount = BigDecimal.ZERO;
        this.frozenAmount = BigDecimal.ZERO;
        this.occupiedAmount = BigDecimal.ZERO;
        this.status = DepositStatus.AVAILABLE;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    public BigDecimal getAvailableAmount() {
        return amount.subtract(frozenAmount).subtract(occupiedAmount);
    }
}
