package com.newbieking.sellout.dto;

import lombok.Data;

/**
 * 沽清状态查询DTO (用于查询已设置的沽清库存情况)
 */
@Data
public class SellOutStatusDTO {
    
    /**
     * 配置ID
     */
    private Long configId;
    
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
     * 沽清类型
     */
    private String sellOutType;
    
    /**
     * 沽清类型描述
     */
    private String sellOutTypeDesc;
    
    /**
     * 沽清库存总数(周期设置的没有总数，显示为null或-)
     */
    private Integer totalLimit;
    
    /**
     * 当前剩余的沽清库存数量
     */
    private Integer remainingStock;
    
    /**
     * 当前已售出数量
     */
    private Integer soldQuantity;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 周期类型描述
     */
    private String periodTypeDesc;
    
    /**
     * 自动取消类型描述
     */
    private String autoCancelTypeDesc;
}
