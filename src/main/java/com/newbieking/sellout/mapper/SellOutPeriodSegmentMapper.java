package com.newbieking.sellout.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newbieking.sellout.entity.SellOutPeriodSegment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalTime;
import java.util.List;

/**
 * 周期餐段设置Mapper
 */
@Mapper
public interface SellOutPeriodSegmentMapper extends BaseMapper<SellOutPeriodSegment> {
    
    /**
     * 根据配置ID查询餐段列表
     */
    @Select("SELECT * FROM sell_out_period_segment WHERE config_id = #{configId} ORDER BY sort_order")
    List<SellOutPeriodSegment> selectByConfigId(@Param("configId") Long configId);
    
    /**
     * 根据时间查询当前生效的餐段
     */
    @Select("SELECT * FROM sell_out_period_segment WHERE config_id = #{configId} " +
            "AND start_time <= #{time} AND end_time >= #{time} LIMIT 1")
    SellOutPeriodSegment selectByConfigIdAndTime(@Param("configId") Long configId, @Param("time") LocalTime time);
}
