package com.newbieking.sellout.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 餐品沽清信息DTO (用于查询餐品列表展示剩余库存)
 */
@Data
public class DishSellOutInfoDTO {
    
    /**
     * 餐品ID
     */
    private Long dishId;
    
    /**
     * 餐品名称
     */
    private String dishName;
    
    /**
     * 规格ID
     */
    private Long specId;
    
    /**
     * 规格名称
     */
    private String specName;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 是否有沽清设置
     */
    private Boolean hasSellOut;
    
    /**
     * 沽清类型
     */
    private String sellOutType;
    
    /**
     * 沽清类型描述
     */
    private String sellOutTypeDesc;
    
    /**
     * 剩余沽清库存数量(按总数或组合模式时)
     */
    private Integer remainingTotal;
    
    /**
     * 剩余周期库存数量(按周期或组合模式时)
     */
    private Integer remainingPeriod;
    
    /**
     * 当前生效的餐段名称(餐段周期模式)
     */
    private String currentSegmentName;
    
    /**
     * 沽清库存总数(周期设置的没有总数)
     */
    private Integer totalLimit;
    
    /**
     * 当前已售出数量
     */
    private Integer soldQuantity;
}
