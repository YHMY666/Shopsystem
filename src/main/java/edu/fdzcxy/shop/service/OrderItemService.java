package edu.fdzcxy.shop.service;

import edu.fdzcxy.shop.entity.OrderItem;
import edu.fdzcxy.shop.mapper.OrderItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单项服务实现类
 */
@Service
public class OrderItemService {

    @Autowired
    private OrderItemMapper orderItemMapper;

    /**
     * 根据ID查询订单项
     */
    public OrderItem getById(Long id) {
        return orderItemMapper.selectById(id);
    }

    /**
     * 根据订单ID查询所有订单项
     */
    public List<OrderItem> getByOrderId(Long orderId) {
        return orderItemMapper.selectByOrderId(orderId);
    }

    /**
     * 根据商品ID查询订单项
     */
    public List<OrderItem> getByProductId(Integer productId) {
        return orderItemMapper.selectByProductId(productId);
    }

    /**
     * 创建订单项
     */
    @Transactional
    public int create(OrderItem orderItem) {
        return orderItemMapper.insert(orderItem);
    }

    /**
     * 批量创建订单项
     */
    @Transactional
    public int batchCreate(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            return 0;
        }
        return orderItemMapper.batchInsert(orderItems);
    }

    /**
     * 更新订单项数量
     */
    @Transactional
    public int updateQuantity(Long id, Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("数量不能为负数");
        }
        return orderItemMapper.updateQuantity(id, quantity);
    }

    /**
     * 删除订单项
     */
    @Transactional
    public int deleteById(Long id) {
        return orderItemMapper.deleteById(id);
    }

    /**
     * 根据订单ID删除所有订单项
     */
    @Transactional
    public int deleteByOrderId(Long orderId) {
        return orderItemMapper.deleteByOrderId(orderId);
    }

    /**
     * 批量删除订单项（根据订单ID列表）
     */
    @Transactional
    public int batchDeleteByOrderIds(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return 0;
        }
        return orderItemMapper.batchDeleteByOrderIds(orderIds);
    }

    /**
     * 统计订单中商品数量
     */
    public int countByOrderId(Long orderId) {
        return orderItemMapper.countByOrderId(orderId);
    }

    /**
     * 根据订单ID列表查询所有订单项
     */
    public List<OrderItem> getByOrderIds(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return List.of();
        }
        return orderItemMapper.selectByOrderIds(orderIds);
    }

    /**
     * 查询包含商品信息的订单项
     */
    public OrderItem getByIdWithProduct(Long id) {
        return orderItemMapper.selectByIdWithProduct(id);
    }

    /**
     * 根据订单ID查询包含商品信息的订单项列表
     */
    public List<OrderItem> getByOrderIdWithProducts(Long orderId) {
        return orderItemMapper.selectByOrderIdWithProducts(orderId);
    }

    /**
     * 计算订单总金额
     */
    public BigDecimal calculateOrderTotalAmount(Long orderId) {
        BigDecimal totalAmount = orderItemMapper.calculateOrderTotalAmount(orderId);
        return totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }


    /**
     * 验证订单项是否存在
     */
    public boolean exists(Long id) {
        if (id == null) {
            return false;
        }
        return orderItemMapper.selectById(id) != null;
    }


    /**
     * 根据订单ID和商品ID查询订单项
     */
    public OrderItem getByOrderIdAndProductId(Long orderId, Integer productId) {
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        return orderItems.stream()
                .filter(item -> productId.equals(item.getProductId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 重新计算订单项金额（用于价格变动时）
     */
    @Transactional
    public int recalculateOrderItemAmount(Long orderItemId, BigDecimal newPrice) {
        OrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            throw new IllegalArgumentException("订单项不存在");
        }

        // 这里可以添加业务逻辑，比如记录价格变更日志等
        // 由于价格字段在数据库中，实际更新需要执行UPDATE操作
        // 这里只是示例，具体实现根据业务需求

        return 1; // 返回更新结果
    }
}