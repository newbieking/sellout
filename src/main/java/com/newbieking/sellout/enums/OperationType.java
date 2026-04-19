package com.newbieking.sellout.enums;

import lombok.Getter;

/**
 * 库存操作类型枚举
 */
@Getter
public enum OperationType {
    
    ORDER_DEDUCT(1, "下单扣减"),
    CANCEL_ROLLBACK(2, "取消回滚"),
    MANUAL_ADJUST(3, "手动调整");
    
    private final int code;
    private final String desc;
    
    OperationType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
