package com.secondhand.swap.enums;

public enum DisputeType {
    PARTY_REGRET("单方反悔"),
    ITEM_MISMATCH("物品不符"),
    LOGISTICS_DAMAGE("物流损坏"),
    DEPOSIT_DISPUTE("保证金争议"),
    OTHER("其他");

    private final String desc;

    DisputeType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
