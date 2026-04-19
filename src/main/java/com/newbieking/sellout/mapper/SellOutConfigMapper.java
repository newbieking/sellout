package com.newbieking.sellout.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newbieking.sellout.entity.SellOutConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 沽清设置Mapper
 */
@Mapper
public interface SellOutConfigMapper extends BaseMapper<SellOutConfig> {
    
    /**
     * 查询餐品的沽清配置（查询未取消的，状态在业务层判断）
     */
    @Select("SELECT * FROM sell_out_config WHERE dish_id = #{dishId} AND spec_id = #{specId} AND status != 0 ORDER BY id DESC LIMIT 1")
    SellOutConfig selectActiveByDishAndSpec(@Param("dishId") Long dishId, @Param("specId") Long specId);
    
    /**
     * 查询所有生效的沽清配置
     */
    @Select("SELECT * FROM sell_out_config WHERE status = 1")
    List<SellOutConfig> selectAllActive();
    
    /**
     * 查询所有未取消的沽清配置（用于定时任务）
     */
    @Select("SELECT * FROM sell_out_config WHERE status != 0")
    List<SellOutConfig> selectAllNotCancelled();
}
