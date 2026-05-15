package com.secondhand.swap.entity;

import com.secondhand.swap.enums.ItemStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Item {
    private String id;
    private String name;
    private String description;
    private String category;
    private String images;
    private BigDecimal originalPrice;
    private BigDecimal estimatedValue;
    private String ownerId;
    private String ownerName;
    private ItemStatus status;
    private String reviewRemark;
    private String reviewerId;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Item() {
        this.status = ItemStatus.DRAFT;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}
