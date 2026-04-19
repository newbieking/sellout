package com.newbieking.sellout.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newbieking.sellout.entity.SellOutInventoryLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 沽清库存扣减日志Mapper
 */
@Mapper
public interface SellOutInventoryLogMapper extends BaseMapper<SellOutInventoryLog> {
}
