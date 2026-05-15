package com.secondhand.swap.enums;

public enum ItemStatus {
    DRAFT("草稿"),
    PENDING_REVIEW("待审核"),
    APPROVED("已审核"),
    REJECTED("已拒绝"),
    AVAILABLE("可交换"),
    LOCKED("已锁定"),
    EXCHANGING("交换中"),
    EXCHANGED("已交换"),
    ABNORMAL("异常");

    private final String desc;

    ItemStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
