package com.secondhand.swap.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SwapRequest {
    private String initiatorId;
    private String initiatorItemId;
    private String counterpartId;
    private String counterpartItemId;
    private BigDecimal initiatorDeposit;
    private BigDecimal counterpartDeposit;
    private String remark;
}
