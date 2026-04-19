package com.newbieking.sellout.dto;

import lombok.Data;

/**
 * 扣减库存请求DTO
 */
@Data
public class DeductRequestDTO {
    
    /**
     * 餐品ID
     */
    private Long dishId;
    
    /**
     * 规格ID
     */
    private Long specId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 扣减数量
     */
    private Integer quantity;
}
