package com.newbieking.sellout.controller;

import com.newbieking.sellout.dto.*;
import com.newbieking.sellout.service.SellOutService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 沽清管理Controller
 */
@RestController
@RequestMapping("/api/sellout")
@RequiredArgsConstructor
public class SellOutController {
    
    private final SellOutService sellOutService;
    
    /**
     * 创建沽清设置
     */
    @PostMapping("/config")
    public ApiResponse<SellOutConfigDTO> createConfig(@RequestBody SellOutConfigDTO configDTO) {
        return ApiResponse.success(sellOutService.createSellOutConfig(configDTO));
    }
    
    /**
     * 更新沽清设置
     */
    @PutMapping("/config/{id}")
    public ApiResponse<SellOutConfigDTO> updateConfig(@PathVariable Long id, @RequestBody SellOutConfigDTO configDTO) {
        return ApiResponse.success(sellOutService.updateSellOutConfig(id, configDTO));
    }
    
    /**
     * 取消沽清设置
     */
    @DeleteMapping("/config/{id}")
    public ApiResponse<Void> cancelConfig(@PathVariable Long id) {
        sellOutService.cancelSellOutConfig(id);
        return ApiResponse.success();
    }
    
    /**
     * 获取沽清设置详情
     */
    @GetMapping("/config/{id}")
    public ApiResponse<SellOutConfigDTO> getConfig(@PathVariable Long id) {
        return ApiResponse.success(sellOutService.getSellOutConfig(id));
    }
    
    /**
     * 查询所有餐品及当前剩余沽清库存
     */
    @GetMapping("/dishes")
    public ApiResponse<List<DishSellOutInfoDTO>> queryAllDishWithSellOutInfo() {
        return ApiResponse.success(sellOutService.queryAllDishWithSellOutInfo());
    }
    
    /**
     * 查询已设置的所有餐品沽清库存情况
     */
    @GetMapping("/status")
    public ApiResponse<List<SellOutStatusDTO>> queryAllSellOutStatus() {
        return ApiResponse.success(sellOutService.queryAllSellOutStatus());
    }
    
    /**
     * 检查库存是否充足
     */
    @GetMapping("/check")
    public ApiResponse<Boolean> checkInventory(
            @RequestParam Long dishId,
            @RequestParam Long specId,
            @RequestParam Integer quantity) {
        return ApiResponse.success(sellOutService.checkInventory(dishId, specId, quantity));
    }
    
    /**
     * 扣减沽清库存(下单时调用)
     */
    @PostMapping("/deduct")
    public ApiResponse<Boolean> deductInventory(@RequestBody DeductRequestDTO request) {
        return ApiResponse.success(sellOutService.deductSellOutInventory(request));
    }
    
    /**
     * 回滚沽清库存(取消订单时调用)
     */
    @PostMapping("/rollback")
    public ApiResponse<Boolean> rollbackInventory(@RequestBody DeductRequestDTO request) {
        return ApiResponse.success(sellOutService.rollbackSellOutInventory(request));
    }
}
