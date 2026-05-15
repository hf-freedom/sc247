package com.secondhand.swap.dto;

import com.secondhand.swap.enums.DisputeType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DisputeRequest {
    private String orderId;
    private String complainantId;
    private DisputeType type;
    private String description;
    private String evidence;
}
