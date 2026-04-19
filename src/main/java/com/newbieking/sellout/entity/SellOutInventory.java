package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 沽清库存记录实体
 */
@Data
@TableName("sell_out_inventory")
public class SellOutInventory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 沽清配置ID
     */
    private Long configId;
    
    /**
     * 当前周期日期(营业日周期或总数模式时使用)
     */
    private LocalDate currentPeriodDate;
    
    /**
     * 当前餐段ID(餐段周期模式时使用)
     */
    private Long currentSegmentId;
    
    /**
     * 剩余总数(按总数或组合模式)
     */
    private Integer remainingTotal;
    
    /**
     * 剩余周期限量(按周期或组合模式)
     */
    private Integer remainingPeriod;
    
    /**
     * 已售总数
     */
    private Integer soldTotal;
    
    /**
     * 周期内已售数量
     */
    private Integer soldPeriod;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
