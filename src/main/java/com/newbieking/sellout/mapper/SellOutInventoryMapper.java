package com.newbieking.sellout.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newbieking.sellout.entity.SellOutConfig;
import com.newbieking.sellout.entity.SellOutInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;

/**
 * 沽清库存记录Mapper
 */
@Mapper
public interface SellOutInventoryMapper extends BaseMapper<SellOutInventory> {
    
    /**
     * 根据配置ID和日期查询库存
     */
    @Select("SELECT * FROM sell_out_inventory WHERE config_id = #{configId} " +
            "AND current_period_date = #{date}")
    SellOutInventory selectByConfigAndDate(@Param("configId") Long configId, @Param("date") LocalDate date);
    
    /**
     * 根据配置ID、日期和餐段查询库存
     */
    @Select("SELECT * FROM sell_out_inventory WHERE config_id = #{configId} " +
            "AND current_period_date = #{date} AND current_segment_id = #{segmentId}")
    SellOutInventory selectByConfigDateAndSegment(@Param("configId") Long configId, 
                                                   @Param("date") LocalDate date,
                                                   @Param("segmentId") Long segmentId);
    
    /**
     * 扣减总数库存
     */
    @Update("UPDATE sell_out_inventory SET remaining_total = remaining_total - #{quantity}, " +
            "sold_total = sold_total + #{quantity}, update_time = NOW() " +
            "WHERE id = #{id} AND remaining_total >= #{quantity}")
    int deductTotal(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 扣减周期库存
     */
    @Update("UPDATE sell_out_inventory SET remaining_period = remaining_period - #{quantity}, " +
            "sold_period = sold_period + #{quantity}, update_time = NOW() " +
            "WHERE id = #{id} AND remaining_period >= #{quantity}")
    int deductPeriod(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 同时扣减总数和周期库存
     */
    @Update("UPDATE sell_out_inventory SET " +
            "remaining_total = remaining_total - #{quantity}, " +
            "remaining_period = remaining_period - #{quantity}, " +
            "sold_total = sold_total + #{quantity}, " +
            "sold_period = sold_period + #{quantity}, " +
            "update_time = NOW() " +
            "WHERE id = #{id} AND remaining_total >= #{quantity} AND remaining_period >= #{quantity}")
    int deductBoth(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Select("SELECT * FROM sell_out_inventory WHERE config_id = #{configId}")
    SellOutInventory selectByConfig(Long configId);
}
