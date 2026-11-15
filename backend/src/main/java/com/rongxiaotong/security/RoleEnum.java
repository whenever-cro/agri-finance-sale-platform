package com.rongxiaotong.security;

/** 四类角色，取值来自《数据库设计说明书》sys_user.role。 */
public enum RoleEnum {

    FARMER(1, "农户"),
    INVESTOR(2, "投资方"),
    PARTNER(3, "合作方"),
    ADMIN(9, "管理员");

    private final int code;
    private final String label;

    RoleEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static RoleEnum of(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoleEnum role : values()) {
            if (role.code == code) {
                return role;
            }
        }
        return null;
    }
}
