package com.secondhand.swap.enums;

public enum LogisticsStatus {
    PENDING_SHIP("待发货"),
    SHIPPED("已发货"),
    IN_TRANSIT("运输中"),
    DELIVERED("已送达"),
    RECEIVED("已签收"),
    ABNORMAL("异常");

    private final String desc;

    LogisticsStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
