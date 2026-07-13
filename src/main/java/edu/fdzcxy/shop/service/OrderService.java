package edu.fdzcxy.shop.service;

import edu.fdzcxy.shop.entity.Order;
import edu.fdzcxy.shop.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 根据ID查询订单
     */
    public Order getById(Long id) {
        try {
            return orderMapper.selectById(id);
        } catch (Exception e) {
//            log.error("查询订单失败，订单ID: {}", id, e);
            throw new RuntimeException("查询订单失败", e);
        }
    }

    /**
     * 根据订单号查询订单
     */
    public Order getByOrderNo(String orderNo) {
        try {
            return orderMapper.selectByOrderNo(orderNo);
        } catch (Exception e) {
//            log.error("查询订单失败，订单号: {}", orderNo, e);
            throw new RuntimeException("查询订单失败", e);
        }
    }

    /**
     * 根据用户ID查询订单列表
     */
    public List<Order> getByUserId(Integer userId) {
        try {
            return orderMapper.selectByUserId(userId);
        } catch (Exception e) {
//            log.error("查询用户订单失败，用户ID: {}", userId, e);
            throw new RuntimeException("查询用户订单失败", e);
        }
    }

    /**
     * 根据状态查询订单列表
     */
    public List<Order> getByStatus(Integer status) {
        try {
            return orderMapper.selectByStatus(status);
        } catch (Exception e) {
//            log.error("根据状态查询订单失败，状态: {}", status, e);
            throw new RuntimeException("查询订单失败", e);
        }
    }

    /**
     * 查询所有订单
     */
    public List<Order> getAll() {
        try {
            return orderMapper.selectAll();
        } catch (Exception e) {
//            log.error("查询所有订单失败", e);
            throw new RuntimeException("查询所有订单失败", e);
        }
    }

    /**
     * 创建订单
     */
    @Transactional
    public Long create(Order order) {
        try {
            // 设置创建时间和更新时间
            LocalDateTime now = LocalDateTime.now();
            order.setCreatedTime(now);
            order.setUpdatedTime(now);

            int result = orderMapper.insert(order);
            if (result > 0) {
//                log.info("创建订单成功，订单ID: {}, 订单号: {}", order.getId(), order.getOrderNo());
                return order.getId();
            } else {
                throw new RuntimeException("创建订单失败");
            }
        } catch (Exception e) {
//            log.error("创建订单失败，订单号: {}", order.getOrderNo(), e);
            throw new RuntimeException("创建订单失败", e);
        }
    }

    /**
     * 更新订单信息
     */
    @Transactional
    public boolean update(Order order) {
        try {
            // 设置更新时间
            order.setUpdatedTime(LocalDateTime.now());

            int result = orderMapper.update(order);
            if (result > 0) {
//                log.info("更新订单成功，订单ID: {}", order.getId());
                return true;
            } else {
//                log.warn("更新订单失败，订单不存在，订单ID: {}", order.getId());
                return false;
            }
        } catch (Exception e) {
//            log.error("更新订单失败，订单ID: {}", order.getId(), e);
            throw new RuntimeException("更新订单失败", e);
        }
    }

    /**
     * 更新订单状态
     */
    @Transactional
    public boolean updateStatus(Long id, Integer status) {
        try {
            int result = orderMapper.updateStatus(id, status);
            if (result > 0) {
//                log.info("更新订单状态成功，订单ID: {}, 新状态: {}", id, status);
                return true;
            } else {
//                log.warn("更新订单状态失败，订单不存在，订单ID: {}", id);
                return false;
            }
        } catch (Exception e) {
//            log.error("更新订单状态失败，订单ID: {}, 状态: {}", id, status, e);
            throw new RuntimeException("更新订单状态失败", e);
        }
    }

    /**
     * 更新订单金额
     */
    @Transactional
    public boolean updateTotalAmount(Long id, BigDecimal totalAmount) {
        try {
            int result = orderMapper.updateTotalAmount(id, totalAmount);
            if (result > 0) {
//                log.info("更新订单金额成功，订单ID: {}, 新金额: {}", id, totalAmount);
                return true;
            } else {
//                log.warn("更新订单金额失败，订单不存在，订单ID: {}", id);
                return false;
            }
        } catch (Exception e) {
//            log.error("更新订单金额失败，订单ID: {}, 金额: {}", id, totalAmount, e);
            throw new RuntimeException("更新订单金额失败", e);
        }
    }

    /**
     * 删除订单
     */
    @Transactional
    public boolean deleteById(Long id) {
        try {
            int result = orderMapper.deleteById(id);
            if (result > 0) {
//                log.info("删除订单成功，订单ID: {}", id);
                return true;
            } else {
//                log.warn("删除订单失败，订单不存在，订单ID: {}", id);
                return false;
            }
        } catch (Exception e) {
//            log.error("删除订单失败，订单ID: {}", id, e);
            throw new RuntimeException("删除订单失败", e);
        }
    }

    /**
     * 根据用户ID删除订单
     */
    @Transactional
    public boolean deleteByUserId(Integer userId) {
        try {
            int result = orderMapper.deleteByUserId(userId);
            if (result > 0) {
//                log.info("删除用户订单成功，用户ID: {}, 删除数量: {}", userId, result);
                return true;
            } else {
//                log.warn("删除用户订单失败，用户不存在或没有订单，用户ID: {}", userId);
                return false;
            }
        } catch (Exception e) {
//            log.error("删除用户订单失败，用户ID: {}", userId, e);
            throw new RuntimeException("删除用户订单失败", e);
        }
    }

    /**
     * 批量更新订单状态
     */
    @Transactional
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        try {
            if (ids == null || ids.isEmpty()) {
//                log.warn("批量更新订单状态失败，订单ID列表为空");
                return false;
            }

            int result = orderMapper.batchUpdateStatus(ids, status);
            if (result > 0) {
//                log.info("批量更新订单状态成功，影响记录数: {}, 新状态: {}", result, status);
                return true;
            } else {
//                log.warn("批量更新订单状态失败，没有找到对应的订单");
                return false;
            }
        } catch (Exception e) {
//            log.error("批量更新订单状态失败，订单数量: {}, 状态: {}", ids.size(), status, e);
            throw new RuntimeException("批量更新订单状态失败", e);
        }
    }

    /**
     * 分页查询订单
     */
    public List<Order> getByPage(Integer page, Integer pageSize) {
        try {
            if (page < 1) {
                page = 1;
            }
            Integer offset = (page - 1) * pageSize;
            return orderMapper.selectByPage(offset, pageSize);
        } catch (Exception e) {
//            log.error("分页查询订单失败，页码: {}, 页大小: {}", page, pageSize, e);
            throw new RuntimeException("分页查询订单失败", e);
        }
    }

    /**
     * 根据用户ID和状态查询订单
     */
    public List<Order> getByUserIdAndStatus(Integer userId, Integer status) {
        try {
            return orderMapper.selectByUserIdAndStatus(userId, status);
        } catch (Exception e) {
//            log.error("根据用户ID和状态查询订单失败，用户ID: {}, 状态: {}", userId, status, e);
            throw new RuntimeException("查询订单失败", e);
        }
    }


    /**
     * 查询包含订单项的完整订单信息
     */
    public Order getByIdWithItems(Long id) {
        try {
            return orderMapper.selectByIdWithItems(id);
        } catch (Exception e) {
//            log.error("查询订单详情失败，订单ID: {}", id, e);
            throw new RuntimeException("查询订单详情失败", e);
        }
    }

    /**
     * 根据用户ID查询包含订单项的完整订单列表
     */
    public List<Order> getByUserIdWithItems(Integer userId) {
        try {
            return orderMapper.selectByUserIdWithItems(userId);
        } catch (Exception e) {
//            log.error("查询用户订单详情失败，用户ID: {}", userId, e);
            throw new RuntimeException("查询用户订单详情失败", e);
        }
    }

    /**
     * 统计订单总数
     */
    public Long countAll() {
        try {
            return orderMapper.countAll();
        } catch (Exception e) {
//            log.error("统计订单总数失败", e);
            throw new RuntimeException("统计订单总数失败", e);
        }
    }

    /**
     * 根据状态统计订单数量
     */
    public Long countByStatus(Integer status) {
        try {
            return orderMapper.countByStatus(status);
        } catch (Exception e) {
//            log.error("根据状态统计订单数量失败，状态: {}", status, e);
            throw new RuntimeException("统计订单数量失败", e);
        }
    }

    /**
     * 统计用户订单数量
     */
    public Long countByUserId(Integer userId) {
        try {
            return orderMapper.countByUserId(userId);
        } catch (Exception e) {
//            log.error("统计用户订单数量失败，用户ID: {}", userId, e);
            throw new RuntimeException("统计用户订单数量失败", e);
        }
    }

    /**
     * 获取订单金额统计
     */
    public BigDecimal getTotalAmountByStatus(Integer status) {
        try {
            BigDecimal result = orderMapper.getTotalAmountByStatus(status);
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
//            log.error("获取订单金额统计失败，状态: {}", status, e);
            throw new RuntimeException("获取订单金额统计失败", e);
        }
    }

    /**
     * 获取用户总消费金额
     */
    public BigDecimal getUserTotalConsumption(Integer userId) {
        try {
            BigDecimal result = orderMapper.getUserTotalConsumption(userId);
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
//            log.error("获取用户总消费金额失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取用户总消费金额失败", e);
        }
    }

    /**
     * 检查订单是否存在
     */
    public boolean exists(Long id) {
        try {
            return orderMapper.selectById(id) != null;
        } catch (Exception e) {
//            log.error("检查订单是否存在失败，订单ID: {}", id, e);
            return false;
        }
    }

    /**
     * 检查订单号是否存在
     */
    public boolean existsByOrderNo(String orderNo) {
        try {
            return orderMapper.selectByOrderNo(orderNo) != null;
        } catch (Exception e) {
//            log.error("检查订单号是否存在失败，订单号: {}", orderNo, e);
            return false;
        }
    }
}