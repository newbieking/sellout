package com.newbieking.sellout.service;

import com.newbieking.sellout.dto.*;

import java.util.List;

/**
 * 沽清服务接口
 */
public interface SellOutService {
    
    /**
     * 创建沽清设置
     */
    SellOutConfigDTO createSellOutConfig(SellOutConfigDTO configDTO);
    
    /**
     * 更新沽清设置
     */
    SellOutConfigDTO updateSellOutConfig(Long id, SellOutConfigDTO configDTO);
    
    /**
     * 取消沽清设置
     */
    void cancelSellOutConfig(Long id);
    
    /**
     * 获取沽清设置详情
     */
    SellOutConfigDTO getSellOutConfig(Long id);
    
    /**
     * 查询所有餐品列表及当前剩余沽清库存
     */
    List<DishSellOutInfoDTO> queryAllDishWithSellOutInfo();
    
    /**
     * 查询已设置的所有餐品沽清库存情况
     */
    List<SellOutStatusDTO> queryAllSellOutStatus();
    
    /**
     * 扣减沽清库存(下单时调用)
     */
    boolean deductSellOutInventory(DeductRequestDTO request);
    
    /**
     * 回滚沽清库存(取消订单时调用)
     */
    boolean rollbackSellOutInventory(DeductRequestDTO request);
    
    /**
     * 检查库存是否充足
     */
    boolean checkInventory(Long dishId, Long specId, Integer quantity);
    

}
