package edu.fdzcxy.shop.controller;

import edu.fdzcxy.shop.entity.Order;
import edu.fdzcxy.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        try {
            Order order = orderService.getById(id);
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据订单号查询订单
     */
    @GetMapping("/orderNo/{orderNo}")
    public ResponseEntity<Order> getByOrderNo(@PathVariable String orderNo) {
        try {
            Order order = orderService.getByOrderNo(orderNo);
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据用户ID查询订单列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getByUserId(@PathVariable Integer userId) {
        try {
            List<Order> orders = orderService.getByUserId(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据状态查询订单列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getByStatus(@PathVariable Integer status) {
        try {
            List<Order> orders = orderService.getByStatus(status);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 查询所有订单
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        try {
            List<Order> orders = orderService.getAll();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 创建订单
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Order order) {
        try {
            Long orderId = orderService.create(order);
            return ResponseEntity.ok(new CreateOrderResponse(orderId, "订单创建成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更新订单信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Order order) {
        try {
            order.setId(id);
            boolean success = orderService.update(order);
            if (success) {
                return ResponseEntity.ok("订单更新成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更新订单状态
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean success = orderService.updateStatus(id, status);
            if (success) {
                return ResponseEntity.ok("订单状态更新成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更新订单金额
     */
    @PatchMapping("/{id}/amount")
    public ResponseEntity<?> updateTotalAmount(@PathVariable Long id, @RequestParam BigDecimal totalAmount) {
        try {
            boolean success = orderService.updateTotalAmount(id, totalAmount);
            if (success) {
                return ResponseEntity.ok("订单金额更新成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        try {
            boolean success = orderService.deleteById(id);
            if (success) {
                return ResponseEntity.ok("订单删除成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 根据用户ID删除订单
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<?> deleteByUserId(@PathVariable Integer userId) {
        try {
            boolean success = orderService.deleteByUserId(userId);
            if (success) {
                return ResponseEntity.ok("用户订单删除成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 批量更新订单状态
     */
    @PatchMapping("/batch/status")
    public ResponseEntity<?> batchUpdateStatus(@RequestParam List<Long> ids, @RequestParam Integer status) {
        try {
            boolean success = orderService.batchUpdateStatus(ids, status);
            if (success) {
                return ResponseEntity.ok("批量更新订单状态成功");
            } else {
                return ResponseEntity.badRequest().body("批量更新订单状态失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 分页查询订单
     */
    @GetMapping("/page")
    public ResponseEntity<List<Order>> getByPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            List<Order> orders = orderService.getByPage(page, pageSize);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据用户ID和状态查询订单
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<Order>> getByUserIdAndStatus(
            @PathVariable Integer userId,
            @PathVariable Integer status) {
        try {
            List<Order> orders = orderService.getByUserIdAndStatus(userId, status);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 查询包含订单项的完整订单信息
     */
    @GetMapping("/{id}/with-items")
    public ResponseEntity<Order> getByIdWithItems(@PathVariable Long id) {
        try {
            Order order = orderService.getByIdWithItems(id);
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据用户ID查询包含订单项的完整订单列表
     */
    @GetMapping("/user/{userId}/with-items")
    public ResponseEntity<List<Order>> getByUserIdWithItems(@PathVariable Integer userId) {
        try {
            List<Order> orders = orderService.getByUserIdWithItems(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 统计订单总数
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAll() {
        try {
            Long count = orderService.countAll();
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据状态统计订单数量
     */
    @GetMapping("/count/status/{status}")
    public ResponseEntity<Long> countByStatus(@PathVariable Integer status) {
        try {
            Long count = orderService.countByStatus(status);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 统计用户订单数量
     */
    @GetMapping("/count/user/{userId}")
    public ResponseEntity<Long> countByUserId(@PathVariable Integer userId) {
        try {
            Long count = orderService.countByUserId(userId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取订单金额统计
     */
    @GetMapping("/amount/status/{status}")
    public ResponseEntity<BigDecimal> getTotalAmountByStatus(@PathVariable Integer status) {
        try {
            BigDecimal amount = orderService.getTotalAmountByStatus(status);
            return ResponseEntity.ok(amount);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取用户总消费金额
     */
    @GetMapping("/user/{userId}/total-consumption")
    public ResponseEntity<BigDecimal> getUserTotalConsumption(@PathVariable Integer userId) {
        try {
            BigDecimal amount = orderService.getUserTotalConsumption(userId);
            return ResponseEntity.ok(amount);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    /**
     * 检查订单是否存在
     */
    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        try {
            boolean exists = orderService.exists(id);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 检查订单号是否存在
     */
    @GetMapping("/orderNo/{orderNo}/exists")
    public ResponseEntity<Boolean> existsByOrderNo(@PathVariable String orderNo) {
        try {
            boolean exists = orderService.existsByOrderNo(orderNo);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 分页查询结果（包含总数）
     */
    @GetMapping("/page-with-count")
    public ResponseEntity<OrderPageResult> getByPageWithCount(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            List<Order> orders = orderService.getByPage(page, pageSize);
            Long total = orderService.countAll();
            OrderPageResult result = new OrderPageResult(orders, total, page, pageSize);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 创建订单响应类
     */
    public static class CreateOrderResponse {
        private Long orderId;
        private String message;

        public CreateOrderResponse(Long orderId, String message) {
            this.orderId = orderId;
            this.message = message;
        }

        // getter and setter
        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    /**
     * 分页结果类
     */
    public static class OrderPageResult {
        private List<Order> orders;
        private Long total;
        private Integer page;
        private Integer pageSize;

        public OrderPageResult(List<Order> orders, Long total, Integer page, Integer pageSize) {
            this.orders = orders;
            this.total = total;
            this.page = page;
            this.pageSize = pageSize;
        }

        // getter and setter
        public List<Order> getOrders() {
            return orders;
        }

        public void setOrders(List<Order> orders) {
            this.orders = orders;
        }

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public Integer getPageSize() {
            return pageSize;
        }

        public void setPageSize(Integer pageSize) {
            this.pageSize = pageSize;
        }
    }
}