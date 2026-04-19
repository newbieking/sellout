package com.newbieking.sellout.enums;

import lombok.Getter;

/**
 * 自动取消类型枚举(按总数模式)
 */
@Getter
public enum AutoCancelType {
    
    NEVER(1, "永不取消,只能手动取消"),
    BUSINESS_DAY_END(2, "当前营业日结束后自动取消"),
    SEGMENT_END(3, "当前餐段结束后自动取消");
    
    private final int code;
    private final String desc;
    
    AutoCancelType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static AutoCancelType getByCode(int code) {
        for (AutoCancelType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
