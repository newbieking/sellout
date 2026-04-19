package com.newbieking.sellout.enums;

import lombok.Getter;

/**
 * 沽清状态枚举
 */
@Getter
public enum SellOutStatus {
    
    CANCELLED(0, "已取消"),
    ACTIVE(1, "生效中");
    
    private final int code;
    private final String desc;
    
    SellOutStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
