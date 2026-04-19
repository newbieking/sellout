package com.newbieking.sellout.dto;

import lombok.Data;

import java.time.LocalTime;

/**
 * 周期餐段DTO
 */
@Data
public class PeriodSegmentDTO {
    
    private Long id;
    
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
     * 排序
     */
    private Integer sortOrder;
}
