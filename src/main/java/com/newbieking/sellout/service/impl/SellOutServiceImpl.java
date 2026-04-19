package com.newbieking.sellout.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newbieking.sellout.dto.*;
import com.newbieking.sellout.entity.*;
import com.newbieking.sellout.enums.*;
import com.newbieking.sellout.mapper.*;
import com.newbieking.sellout.service.SellOutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.aop.framework.AopProxy;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 沽清服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Lazy))
public class SellOutServiceImpl implements SellOutService {

    private final SellOutConfigMapper configMapper;
    private final SellOutPeriodSegmentMapper segmentMapper;
    private final SellOutInventoryMapper inventoryMapper;
    private final SellOutInventoryLogMapper logMapper;
    private final DishMapper dishMapper;
    private final DishSpecificationMapper specMapper;

    @Autowired
    @Lazy
    private SellOutService sellOutService;

    @Override
    @Transactional
    public SellOutConfigDTO createSellOutConfig(SellOutConfigDTO configDTO) {
        // 校验参数
        validateConfig(configDTO);

        // 检查是否已存在生效的沽清配置（实时判断是否过期）
        SellOutConfig existing = configMapper.selectActiveByDishAndSpec(configDTO.getDishId(), configDTO.getSpecId());
        if (existing != null && isConfigActive(existing, LocalDate.now())) {
            throw new RuntimeException("该餐品规格已存在生效的沽清配置");
        }

        // 创建配置
        SellOutConfig config = new SellOutConfig();
        config.setDishId(configDTO.getDishId());
        config.setSpecId(configDTO.getSpecId());
        config.setSellOutType(configDTO.getSellOutType());
        config.setTotalLimit(configDTO.getTotalLimit());
        config.setTotalAutoCancelType(configDTO.getTotalAutoCancelType());
        config.setPeriodType(configDTO.getPeriodType());
        config.setCombinedTotalLimit(configDTO.getCombinedTotalLimit());
        config.setStatus(SellOutStatus.ACTIVE.getCode());

        configMapper.insert(config);

        // 如果是周期模式或组合模式，保存餐段设置
        if (isPeriodType(configDTO.getSellOutType()) && !CollectionUtils.isEmpty(configDTO.getPeriodSegments())) {
            savePeriodSegments(config.getId(), configDTO.getPeriodSegments());
        }

        // 初始化库存记录
        initInventory(config);

        return getSellOutConfig(config.getId());
    }

    @Override
    @Transactional
    public SellOutConfigDTO updateSellOutConfig(Long id, SellOutConfigDTO configDTO) {
        SellOutConfig config = configMapper.selectById(id);
        if (config == null) {
            throw new RuntimeException("沽清配置不存在");
        }

        if (config.getStatus() == SellOutStatus.CANCELLED.getCode()) {
            throw new RuntimeException("已取消的沽清配置不能修改");
        }

        validateConfig(configDTO);

        // 更新配置
        config.setSellOutType(configDTO.getSellOutType());
        config.setTotalLimit(configDTO.getTotalLimit());
        config.setTotalAutoCancelType(configDTO.getTotalAutoCancelType());
        config.setPeriodType(configDTO.getPeriodType());
        config.setCombinedTotalLimit(configDTO.getCombinedTotalLimit());

        configMapper.updateById(config);

        // 更新餐段设置
        if (isPeriodType(configDTO.getSellOutType())) {
            // 删除旧的餐段设置
            segmentMapper.delete(new QueryWrapper<SellOutPeriodSegment>().eq("config_id", id));
            if (!CollectionUtils.isEmpty(configDTO.getPeriodSegments())) {
                savePeriodSegments(id, configDTO.getPeriodSegments());
            }
        }

        // 重新初始化库存
        inventoryMapper.delete(new QueryWrapper<SellOutInventory>().eq("config_id", id));
        initInventory(config);

        return getSellOutConfig(id);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void cancelSellOutConfig(Long id) {
        SellOutConfig config = configMapper.selectById(id);
        if (config == null) {
            throw new RuntimeException("沽清配置不存在");
        }

        config.setStatus(SellOutStatus.CANCELLED.getCode());
        configMapper.updateById(config);

        log.info("沽清配置已取消: configId={}", id);
    }

    @Override
    public SellOutConfigDTO getSellOutConfig(Long id) {
        SellOutConfig config = configMapper.selectById(id);
        if (config == null) {
            return null;
        }

        return convertToDTO(config);
    }

    @Override
    public List<DishSellOutInfoDTO> queryAllDishWithSellOutInfo() {
        List<DishSellOutInfoDTO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 查询所有餐品及规格
        List<Dish> dishes = dishMapper.selectList(new QueryWrapper<Dish>().eq("status", 1));

        for (Dish dish : dishes) {
            List<DishSpecification> specs = specMapper.selectList(
                    new QueryWrapper<DishSpecification>().eq("dish_id", dish.getId()).eq("status", 1));

            for (DishSpecification spec : specs) {
                DishSellOutInfoDTO dto = new DishSellOutInfoDTO();
                dto.setDishId(dish.getId());
                dto.setDishName(dish.getName());
                dto.setSpecId(spec.getId());
                dto.setSpecName(spec.getSpecName());
                dto.setPrice(spec.getPrice());

                // 查询沽清信息（查询所有未取消的配置）
                SellOutConfig config = configMapper.selectActiveByDishAndSpec(dish.getId(), spec.getId());
                if (config != null && isConfigActive(config, today)) {
                    dto.setHasSellOut(true);
                    dto.setSellOutType(config.getSellOutType());
                    dto.setSellOutTypeDesc(SellOutType.getByCode(config.getSellOutType()).getDesc());

                    // 获取当前库存（按需初始化）
                    SellOutInventory inventory = getCurrentInventory(config);
                    if (inventory != null) {
                        dto.setRemainingTotal(inventory.getRemainingTotal());
                        dto.setRemainingPeriod(inventory.getRemainingPeriod());

                        // 计算已售数量
                        if (SellOutType.TOTAL.getCode().equals(config.getSellOutType())) {
                            dto.setTotalLimit(config.getTotalLimit());
                            dto.setSoldQuantity(inventory.getSoldTotal());
                        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(config.getSellOutType())) {
                            dto.setTotalLimit(config.getCombinedTotalLimit());
                            dto.setSoldQuantity(inventory.getSoldTotal());
                        } else {
                            dto.setSoldQuantity(inventory.getSoldPeriod());
                        }
                    }

                    // 餐段周期模式，获取当前餐段
                    if (config.getPeriodType() != null && PeriodType.SEGMENT.getCode() == config.getPeriodType()) {
                        SellOutPeriodSegment currentSegment = getCurrentSegment(config.getId());
                        if (currentSegment != null) {
                            dto.setCurrentSegmentName(currentSegment.getSegmentName());
                        }
                    }
                } else {
                    dto.setHasSellOut(false);
                }

                result.add(dto);
            }
        }

        return result;
    }

    @Override
    public List<SellOutStatusDTO> queryAllSellOutStatus() {
        List<SellOutStatusDTO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 查询所有未取消的配置（实时判断状态）
        List<SellOutConfig> configs = configMapper.selectAllNotCancelled();

        for (SellOutConfig config : configs) {
            // 实时判断是否生效
            if (!isConfigActive(config, today)) {
                continue;
            }

            SellOutStatusDTO dto = new SellOutStatusDTO();
            dto.setConfigId(config.getId());
            dto.setDishId(config.getDishId());
            dto.setSpecId(config.getSpecId());

            // 查询餐品和规格名称
            Dish dish = dishMapper.selectById(config.getDishId());
            DishSpecification spec = specMapper.selectById(config.getSpecId());
            dto.setDishName(dish != null ? dish.getName() : "");
            dto.setSpecName(spec != null ? spec.getSpecName() : "");

            dto.setSellOutType(config.getSellOutType());
            SellOutType sellOutType = SellOutType.getByCode(config.getSellOutType());
            dto.setSellOutTypeDesc(sellOutType != null ? sellOutType.getDesc() : "");

            // 获取当前库存（按需初始化）
            SellOutInventory inventory = getCurrentInventory(config);
            if (inventory != null) {
                // 计算剩余库存和总数
                if (SellOutType.PERIOD.getCode().equals(config.getSellOutType())) {
                    // 按周期模式没有总数限制
                    dto.setTotalLimit(null);
                    dto.setRemainingStock(inventory.getRemainingPeriod());
                    dto.setSoldQuantity(inventory.getSoldPeriod());
                } else if (SellOutType.TOTAL.getCode().equals(config.getSellOutType())) {
                    dto.setTotalLimit(config.getTotalLimit());
                    dto.setRemainingStock(inventory.getRemainingTotal());
                    dto.setSoldQuantity(inventory.getSoldTotal());
                } else {
                    // 组合模式
                    dto.setTotalLimit(config.getCombinedTotalLimit());
                    // 取总数和周期库存的最小值
                    int remaining = Math.min(inventory.getRemainingTotal(),
                            inventory.getRemainingPeriod() != null ? inventory.getRemainingPeriod() : Integer.MAX_VALUE);
                    dto.setRemainingStock(remaining);
                    dto.setSoldQuantity(inventory.getSoldTotal());
                }
            }

            dto.setStatus("生效中");

            // 周期类型描述
            if (config.getPeriodType() != null) {
                PeriodType periodType = PeriodType.getByCode(config.getPeriodType());
                dto.setPeriodTypeDesc(periodType != null ? periodType.getDesc() : "");
            }

            // 自动取消类型描述
            if (config.getTotalAutoCancelType() != null) {
                AutoCancelType autoCancelType = AutoCancelType.getByCode(config.getTotalAutoCancelType());
                dto.setAutoCancelTypeDesc(autoCancelType != null ? autoCancelType.getDesc() : "");
            }

            result.add(dto);
        }

        return result;
    }

    /**
     * 实时判断配置是否生效
     * 根据当前营业日和餐段判断是否过期
     */
    private boolean isConfigActive(SellOutConfig config, LocalDate today) {
        // 已取消的配置不生效
        if (config.getStatus() == SellOutStatus.CANCELLED.getCode()) {
            return false;
        }

        // 按总数模式：根据创建日期和自动取消类型判断是否过期
        if (SellOutType.TOTAL.getCode().equals(config.getSellOutType())) {
            LocalDate createDate = config.getCreateTime().toLocalDate();

            AutoCancelType autoCancelType = AutoCancelType.getByCode(config.getTotalAutoCancelType());
            if (autoCancelType == null) {
                return true;
            }

            switch (autoCancelType) {
                case NEVER:
                    // 永不取消，一直生效
                    return true;
                case BUSINESS_DAY_END:
                    // 营业日结束后取消，创建日期当天有效
                    return createDate.equals(today);
                case SEGMENT_END:
                    // 餐段结束后取消，需要在当前餐段内
                    if (config.getPeriodType() != null && PeriodType.SEGMENT.getCode() == config.getPeriodType()) {
                        SellOutPeriodSegment currentSegment = getCurrentSegment(config.getId());
                        return currentSegment != null;
                    }
                    return true;
                default:
                    return true;
            }
        }

        // 按周期模式和组合模式：根据当前日期判断是否在新周期内
        // 这些模式每天/每餐段自动刷新，只要有库存记录就说明生效
        return true;
    }

    @Override
    @Transactional
    public boolean deductSellOutInventory(DeductRequestDTO request) {
        SellOutConfig config = configMapper.selectActiveByDishAndSpec(request.getDishId(), request.getSpecId());
        if (config == null) {
            // 没有沽清设置，直接返回成功
            return true;
        }

        SellOutInventory inventory = getCurrentInventory(config);
        if (inventory == null) {
            throw new RuntimeException("沽清库存记录不存在");
        }

        int affected = 0;
        String sellOutType = config.getSellOutType();

        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            // 按总数模式，只扣减总数
            affected = inventoryMapper.deductTotal(inventory.getId(), request.getQuantity());
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            // 按周期模式，只扣减周期库存
            affected = inventoryMapper.deductPeriod(inventory.getId(), request.getQuantity());
        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType)) {
            // 组合模式，同时扣减总数和周期库存
            affected = inventoryMapper.deductBoth(inventory.getId(), request.getQuantity());
        }

        if (affected == 0) {
            throw new RuntimeException("沽清库存不足");
        }

        // 记录日志
        SellOutInventoryLog logEntry = new SellOutInventoryLog();
        logEntry.setConfigId(config.getId());
        logEntry.setInventoryId(inventory.getId());
        logEntry.setOrderNo(request.getOrderNo());
        logEntry.setQuantity(request.getQuantity());

        // 查询更新后的库存
        SellOutInventory updated = inventoryMapper.selectById(inventory.getId());
        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            logEntry.setRemainingAfter(updated.getRemainingTotal());
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            logEntry.setRemainingAfter(updated.getRemainingPeriod());
        } else {
            logEntry.setRemainingAfter(Math.min(updated.getRemainingTotal(), updated.getRemainingPeriod()));
        }

        logEntry.setOperationType(OperationType.ORDER_DEDUCT.getCode());
        logMapper.insert(logEntry);

        return true;
    }

    @Override
    @Transactional
    public boolean rollbackSellOutInventory(DeductRequestDTO request) {
        SellOutConfig config = configMapper.selectActiveByDishAndSpec(request.getDishId(), request.getSpecId());
        if (config == null) {
            return true;
        }

        SellOutInventory inventory = getCurrentInventory(config);
        if (inventory == null) {
            return true;
        }

        String sellOutType = config.getSellOutType();

        // 回滚库存
        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(inventory.getRemainingTotal() + request.getQuantity());
            inventory.setSoldTotal(inventory.getSoldTotal() - request.getQuantity());
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            inventory.setRemainingPeriod(inventory.getRemainingPeriod() + request.getQuantity());
            inventory.setSoldPeriod(inventory.getSoldPeriod() - request.getQuantity());
        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(inventory.getRemainingTotal() + request.getQuantity());
            inventory.setRemainingPeriod(inventory.getRemainingPeriod() + request.getQuantity());
            inventory.setSoldTotal(inventory.getSoldTotal() - request.getQuantity());
            inventory.setSoldPeriod(inventory.getSoldPeriod() - request.getQuantity());
        }

        inventoryMapper.updateById(inventory);

        // 记录日志
        SellOutInventoryLog logEntry = new SellOutInventoryLog();
        logEntry.setConfigId(config.getId());
        logEntry.setInventoryId(inventory.getId());
        logEntry.setOrderNo(request.getOrderNo());
        logEntry.setQuantity(-request.getQuantity());

        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            logEntry.setRemainingAfter(inventory.getRemainingTotal());
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            logEntry.setRemainingAfter(inventory.getRemainingPeriod());
        } else {
            logEntry.setRemainingAfter(Math.min(inventory.getRemainingTotal(), inventory.getRemainingPeriod()));
        }

        logEntry.setOperationType(OperationType.CANCEL_ROLLBACK.getCode());
        logMapper.insert(logEntry);

        return true;
    }

    @Override
    public boolean checkInventory(Long dishId, Long specId, Integer quantity) {
        SellOutConfig config = configMapper.selectActiveByDishAndSpec(dishId, specId);
        if (config == null) {
            return true;
        }

        SellOutInventory inventory = getCurrentInventory(config);
        if (inventory == null) {
            return false;
        }

        String sellOutType = config.getSellOutType();

        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            return inventory.getRemainingTotal() >= quantity;
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            return inventory.getRemainingPeriod() >= quantity;
        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType)) {
            return inventory.getRemainingTotal() >= quantity && inventory.getRemainingPeriod() >= quantity;
        }

        return true;
    }

    // ==================== 私有方法 ====================

    private void validateConfig(SellOutConfigDTO dto) {
        SellOutType sellOutType = SellOutType.getByCode(dto.getSellOutType());
        if (sellOutType == null) {
            throw new RuntimeException("无效的沽清类型");
        }

        // 按总数模式校验
        if (SellOutType.TOTAL.equals(sellOutType)) {
            if (dto.getTotalLimit() == null || dto.getTotalLimit() <= 0) {
                throw new RuntimeException("按总数模式必须设置总数限制");
            }
            if (dto.getTotalAutoCancelType() == null) {
                throw new RuntimeException("按总数模式必须设置自动取消类型");
            }
        }

        // 按周期模式校验
        if (SellOutType.PERIOD.equals(sellOutType)) {
            if (dto.getPeriodType() == null) {
                throw new RuntimeException("按周期模式必须设置周期类型");
            }
            if (PeriodType.SEGMENT.getCode() == dto.getPeriodType()) {
                if (CollectionUtils.isEmpty(dto.getPeriodSegments())) {
                    throw new RuntimeException("餐段周期模式必须设置餐段");
                }
            }
        }

        // 组合模式校验
        if (SellOutType.TOTAL_PERIOD.equals(sellOutType)) {
            if (dto.getCombinedTotalLimit() == null || dto.getCombinedTotalLimit() <= 0) {
                throw new RuntimeException("组合模式必须设置总数限制");
            }
            if (dto.getPeriodType() == null) {
                throw new RuntimeException("组合模式必须设置周期类型");
            }
            if (PeriodType.SEGMENT.getCode() == dto.getPeriodType() && CollectionUtils.isEmpty(dto.getPeriodSegments())) {
                throw new RuntimeException("餐段周期模式必须设置餐段");
            }
        }
    }

    private boolean isPeriodType(String sellOutType) {
        return SellOutType.PERIOD.getCode().equals(sellOutType)
                || SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType);
    }

    private void savePeriodSegments(Long configId, List<PeriodSegmentDTO> segments) {
        for (int i = 0; i < segments.size(); i++) {
            PeriodSegmentDTO dto = segments.get(i);
            SellOutPeriodSegment segment = new SellOutPeriodSegment();
            segment.setConfigId(configId);
            segment.setSegmentName(dto.getSegmentName());
            segment.setStartTime(dto.getStartTime());
            segment.setEndTime(dto.getEndTime());
            segment.setPeriodLimit(dto.getPeriodLimit());
            segment.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : i);
            segmentMapper.insert(segment);
        }
    }

    private void initInventory(SellOutConfig config) {
        SellOutInventory inventory = new SellOutInventory();
        inventory.setConfigId(config.getId());
        inventory.setCurrentPeriodDate(LocalDate.now());

        // 初始化默认值为0
        inventory.setRemainingTotal(0);
        inventory.setRemainingPeriod(0);
        inventory.setSoldTotal(0);
        inventory.setSoldPeriod(0);

        String sellOutType = config.getSellOutType();

        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(config.getTotalLimit());
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            if (PeriodType.BUSINESS_DAY.getCode() == config.getPeriodType()) {
                // 营业日周期，需要查询餐段设置
                List<SellOutPeriodSegment> segments = segmentMapper.selectByConfigId(config.getId());
                if (!CollectionUtils.isEmpty(segments)) {
                    // 取第一个餐段的限制
                    inventory.setRemainingPeriod(segments.get(0).getPeriodLimit());
                }
            } else {
                // 餐段周期，获取当前餐段
                SellOutPeriodSegment currentSegment = getCurrentSegment(config.getId());
                if (currentSegment != null) {
                    inventory.setCurrentSegmentId(currentSegment.getId());
                    inventory.setRemainingPeriod(currentSegment.getPeriodLimit());
                }
            }
        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(config.getCombinedTotalLimit());

            if (PeriodType.BUSINESS_DAY.getCode() == config.getPeriodType()) {
                List<SellOutPeriodSegment> segments = segmentMapper.selectByConfigId(config.getId());
                if (!CollectionUtils.isEmpty(segments)) {
                    inventory.setRemainingPeriod(segments.get(0).getPeriodLimit());
                }
            } else {
                SellOutPeriodSegment currentSegment = getCurrentSegment(config.getId());
                if (currentSegment != null) {
                    inventory.setCurrentSegmentId(currentSegment.getId());
                    inventory.setRemainingPeriod(currentSegment.getPeriodLimit());
                }
            }
        }

        inventoryMapper.insert(inventory);
    }

    private SellOutInventory getCurrentInventory(SellOutConfig config) {
        LocalDate today = LocalDate.now();

        // 先判断配置是否已过期
        if (!isConfigActive(config, today)) {
            sellOutService.cancelSellOutConfig(config.getId());
            throw new RuntimeException("沽清库存记录已过期");
        }

        SellOutInventory inventory = null;
        if (SellOutType.TOTAL.getCode().equals(config.getSellOutType())) {
            return inventoryMapper.selectByConfig(config.getId());
        }
        if (config.getPeriodType() != null && PeriodType.SEGMENT.getCode() == config.getPeriodType()) {
            SellOutPeriodSegment currentSegment = getCurrentSegment(config.getId());
            if (currentSegment != null) {
                inventory = inventoryMapper.selectByConfigDateAndSegment(config.getId(), today, currentSegment.getId());
                // 如果没有记录，说明是新周期，初始化库存
                if (inventory == null) {
                    inventory = initInventoryForPeriod(config, today, currentSegment.getId(), currentSegment.getPeriodLimit());
                }
            } else {
                log.warn("当前不在营业时段，当前时段{}-{}", today, LocalTime.now());
                throw new RuntimeException("当前不在营业时段，当前时段%s-%s".formatted(today, LocalTime.now()));
            }
        } else {
            inventory = inventoryMapper.selectByConfigAndDate(config.getId(), today);
            // 如果没有记录，说明是新周期，初始化库存
            if (inventory == null) {
                Integer periodLimit = null;
                if (isPeriodType(config.getSellOutType())) {
                    // 营业日周期，获取餐段限制
                    List<SellOutPeriodSegment> segments = segmentMapper.selectByConfigId(config.getId());
                    if (!CollectionUtils.isEmpty(segments)) {
                        periodLimit = segments.get(0).getPeriodLimit();
                    }
                }
                inventory = initInventoryForPeriod(config, today, null, periodLimit);
            }
        }

        return inventory;
    }

    /**
     * 为新周期初始化库存记录
     */
    private SellOutInventory initInventoryForPeriod(SellOutConfig config, LocalDate date, Long segmentId, Integer periodLimit) {
        SellOutInventory inventory = new SellOutInventory();
        inventory.setConfigId(config.getId());
        inventory.setCurrentPeriodDate(date);
        inventory.setCurrentSegmentId(segmentId);
        inventory.setSoldTotal(0);
        inventory.setSoldPeriod(0);

        String sellOutType = config.getSellOutType();

        if (SellOutType.TOTAL.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(config.getTotalLimit());
            inventory.setRemainingPeriod(0);
        } else if (SellOutType.PERIOD.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(0);
            inventory.setRemainingPeriod(periodLimit != null ? periodLimit : 0);
        } else if (SellOutType.TOTAL_PERIOD.getCode().equals(sellOutType)) {
            inventory.setRemainingTotal(config.getCombinedTotalLimit());
            inventory.setRemainingPeriod(periodLimit != null ? periodLimit : 0);
        }

        inventoryMapper.insert(inventory);
        log.info("为新周期初始化库存: configId={}, date={}, segmentId={}", config.getId(), date, segmentId);

        return inventory;
    }

    private SellOutPeriodSegment getCurrentSegment(Long configId) {
        return segmentMapper.selectByConfigIdAndTime(configId, LocalTime.now());
    }


    private SellOutConfigDTO convertToDTO(SellOutConfig config) {
        SellOutConfigDTO dto = new SellOutConfigDTO();
        dto.setId(config.getId());
        dto.setDishId(config.getDishId());
        dto.setSpecId(config.getSpecId());
        dto.setSellOutType(config.getSellOutType());
        dto.setTotalLimit(config.getTotalLimit());
        dto.setTotalAutoCancelType(config.getTotalAutoCancelType());
        dto.setPeriodType(config.getPeriodType());
        dto.setCombinedTotalLimit(config.getCombinedTotalLimit());

        // 查询餐段设置
        if (isPeriodType(config.getSellOutType())) {
            List<SellOutPeriodSegment> segments = segmentMapper.selectByConfigId(config.getId());
            List<PeriodSegmentDTO> segmentDTOs = new ArrayList<>();
            for (SellOutPeriodSegment segment : segments) {
                PeriodSegmentDTO sDto = new PeriodSegmentDTO();
                sDto.setId(segment.getId());
                sDto.setSegmentName(segment.getSegmentName());
                sDto.setStartTime(segment.getStartTime());
                sDto.setEndTime(segment.getEndTime());
                sDto.setPeriodLimit(segment.getPeriodLimit());
                sDto.setSortOrder(segment.getSortOrder());
                segmentDTOs.add(sDto);
            }
            dto.setPeriodSegments(segmentDTOs);
        }

        return dto;
    }
}
