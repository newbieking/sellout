package com.newbieking.sellout.enums;

import lombok.Getter;

/**
 * 周期类型枚举
 */
@Getter
public enum PeriodType {
    
    BUSINESS_DAY(1, "按营业日为周期"),
    SEGMENT(2, "按餐段为周期");
    
    private final int code;
    private final String desc;
    
    PeriodType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static PeriodType getByCode(int code) {
        for (PeriodType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
