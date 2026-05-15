package com.secondhand.swap.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsVO {
    private Long totalOrders;
    private Long completedOrders;
    private Long cancelledOrders;
    private Long disputeOrders;
    private Double successRate;
    private Double disputeRate;
    private Double avgCycleHours;
    private BigDecimal totalDeductAmount;
}
