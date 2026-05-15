package com.secondhand.swap.enums;

public enum DisputeStatus {
    PENDING("待处理"),
    PROCESSING("处理中"),
    RESOLVED("已解决"),
    ESCALATED("已升级"),
    CLOSED("已关闭");

    private final String desc;

    DisputeStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
