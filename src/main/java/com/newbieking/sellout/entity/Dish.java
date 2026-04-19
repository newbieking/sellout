package com.newbieking.sellout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 餐品实体
 */
@Data
@TableName("dish")
public class Dish {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 餐品名称
     */
    private String name;
    
    /**
     * 餐品编码
     */
    private String code;
    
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
