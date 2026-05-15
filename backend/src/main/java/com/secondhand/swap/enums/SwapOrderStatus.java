package com.secondhand.swap.enums;

public enum SwapOrderStatus {
    PENDING_MATCH("待匹配"),
    PENDING_CONFIRM("待确认"),
    CONFIRMED("已确认"),
    IN_TRANSIT("交接中"),
    COMPLETED("已完成"),
    IN_DISPUTE("纠纷中"),
    CANCELLED("已取消"),
    CLOSED("已关闭");

    private final String desc;

    SwapOrderStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
