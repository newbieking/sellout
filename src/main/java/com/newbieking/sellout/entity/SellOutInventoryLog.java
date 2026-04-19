package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 沽清库存扣减日志实体
 */
@Data
@TableName("sell_out_inventory_log")
public class SellOutInventoryLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 沽清配置ID
     */
    private Long configId;
    
    /**
     * 库存记录ID
     */
    private Long inventoryId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 扣减数量(正数为扣减,负数为回滚)
     */
    private Integer quantity;
    
    /**
     * 扣减后剩余数量
     */
    private Integer remainingAfter;
    
    /**
     * 操作类型: 1-下单扣减, 2-取消回滚, 3-手动调整
     */
    private Integer operationType;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
