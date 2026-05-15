package com.secondhand.swap.enums;

public enum DepositStatus {
    AVAILABLE("可用"),
    FROZEN("冻结"),
    OCCUPIED("占用"),
    DEDUCTED("已扣除"),
    REFUNDED("已退还"),
    ABNORMAL("异常");

    private final String desc;

    DepositStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
