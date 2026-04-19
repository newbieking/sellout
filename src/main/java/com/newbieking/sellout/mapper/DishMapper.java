package com.newbieking.sellout.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newbieking.sellout.entity.Dish;
import org.apache.ibatis.annotations.Mapper;

/**
 * 餐品Mapper
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {
}
