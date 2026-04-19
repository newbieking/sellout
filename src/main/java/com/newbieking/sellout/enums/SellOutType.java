package com.newbieking.sellout.enums;

import lombok.Getter;

/**
 * 沽清类型枚举
 */
@Getter
public enum SellOutType {
    
    TOTAL("TOTAL", "按总数"),
    PERIOD("PERIOD", "按周期"),
    TOTAL_PERIOD("TOTAL_PERIOD", "限制总数的周期型");
    
    private final String code;
    private final String desc;
    
    SellOutType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static SellOutType getByCode(String code) {
        for (SellOutType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
