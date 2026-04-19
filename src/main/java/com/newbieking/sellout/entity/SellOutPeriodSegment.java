package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 周期餐段设置实体
 */
@Data
@TableName("sell_out_period_segment")
public class SellOutPeriodSegment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 沽清配置ID
     */
    private Long configId;
    
    /**
     * 餐段名称(如:早餐/午餐/晚餐)
     */
    private String segmentName;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 该餐段的限量数量
     */
    private Integer periodLimit;
    
    /**
     * 排序(用于确定餐段顺序)
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
