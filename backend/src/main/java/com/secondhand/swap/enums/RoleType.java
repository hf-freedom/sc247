package com.secondhand.swap.enums;

public enum RoleType {
    APPLICANT("申请人"),
    APPROVER("审批人"),
    ADMIN("管理员"),
    EXECUTOR("执行人");

    private final String desc;

    RoleType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
