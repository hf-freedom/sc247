package com.secondhand.swap.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemReviewRequest {
    private String itemId;
    private String reviewerId;
    private Boolean approved;
    private String remark;
    private BigDecimal estimatedValue;
}
