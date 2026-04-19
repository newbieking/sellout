package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 餐品规格实体
 */
@Data
@TableName("dish_specification")
public class DishSpecification {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐品ID
     */
    private Long dishId;
    
    /**
     * 规格名称(如:大份/小份)
     */
    private String specName;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 状态: 0-停用, 1-启用
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
