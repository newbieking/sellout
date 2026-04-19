package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 沽清设置实体
 */
@Data
@TableName("sell_out_config")
public class SellOutConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐品ID
     */
    private Long dishId;
    
    /**
     * 规格ID
     */
    private Long specId;
    
    /**
     * 沽清类型: TOTAL-按总数, PERIOD-按周期, TOTAL_PERIOD-限制总数的周期型
     */
    private String sellOutType;
    
    /**
     * 总数限制(按总数或组合模式时使用)
     */
    private Integer totalLimit;
    
    /**
     * 自动取消类型: 1-永不取消, 2-营业日结束取消, 3-餐段结束取消
     */
    private Integer totalAutoCancelType;
    
    /**
     * 周期类型: 1-营业日周期, 2-餐段周期(按周期或组合模式时使用)
     */
    private Integer periodType;
    
    /**
     * 组合模式的总数限制
     */
    private Integer combinedTotalLimit;
    
    /**
     * 状态: 0-已取消, 1-生效中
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
    
    /**
     * 周期餐段列表(非数据库字段)
     */
    @TableField(exist = false)
    private List<SellOutPeriodSegment> periodSegments;
}
