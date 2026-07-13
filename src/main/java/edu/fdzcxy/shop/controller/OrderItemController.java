package edu.fdzcxy.shop.controller;

import edu.fdzcxy.shop.entity.OrderItem;
import edu.fdzcxy.shop.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单项控制器
 */
@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    /**
     * 根据ID查询订单项
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderItem> getById(@PathVariable Long id) {
        try {
            OrderItem orderItem = orderItemService.getById(id);
            if (orderItem == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(orderItem);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据订单ID查询所有订单项
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItem>> getByOrderId(@PathVariable Long orderId) {
        try {
            List<OrderItem> orderItems = orderItemService.getByOrderId(orderId);
            return ResponseEntity.ok(orderItems);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据商品ID查询订单项
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<OrderItem>> getByProductId(@PathVariable Integer productId) {
        try {
            List<OrderItem> orderItems = orderItemService.getByProductId(productId);
            return ResponseEntity.ok(orderItems);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 创建订单项
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody OrderItem orderItem) {
        try {
            int result = orderItemService.create(orderItem);
            if (result > 0) {
                return ResponseEntity.ok("订单项创建成功");
            } else {
                return ResponseEntity.badRequest().body("订单项创建失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 批量创建订单项
     */
    @PostMapping("/batch")
    public ResponseEntity<?> batchCreate(@RequestBody List<OrderItem> orderItems) {
        try {
            int result = orderItemService.batchCreate(orderItems);
            if (result > 0) {
                return ResponseEntity.ok("成功创建 " + result + " 个订单项");
            } else {
                return ResponseEntity.badRequest().body("批量创建订单项失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更新订单项数量
     */
    @PatchMapping("/{id}/quantity")
    public ResponseEntity<?> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        try {
            int result = orderItemService.updateQuantity(id, quantity);
            if (result > 0) {
                return ResponseEntity.ok("订单项数量更新成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 删除订单项
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        try {
            int result = orderItemService.deleteById(id);
            if (result > 0) {
                return ResponseEntity.ok("订单项删除成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 根据订单ID删除所有订单项
     */
    @DeleteMapping("/order/{orderId}")
    public ResponseEntity<?> deleteByOrderId(@PathVariable Long orderId) {
        try {
            int result = orderItemService.deleteByOrderId(orderId);
            if (result > 0) {
                return ResponseEntity.ok("成功删除 " + result + " 个订单项");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 批量删除订单项（根据订单ID列表）
     */
    @DeleteMapping("/batch/orders")
    public ResponseEntity<?> batchDeleteByOrderIds(@RequestBody List<Long> orderIds) {
        try {
            int result = orderItemService.batchDeleteByOrderIds(orderIds);
            if (result > 0) {
                return ResponseEntity.ok("成功删除 " + result + " 个订单项");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 统计订单中商品数量
     */
    @GetMapping("/order/{orderId}/count")
    public ResponseEntity<Integer> countByOrderId(@PathVariable Long orderId) {
        try {
            int count = orderItemService.countByOrderId(orderId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据订单ID列表查询所有订单项
     */
    @PostMapping("/batch/orders")
    public ResponseEntity<List<OrderItem>> getByOrderIds(@RequestBody List<Long> orderIds) {
        try {
            List<OrderItem> orderItems = orderItemService.getByOrderIds(orderIds);
            return ResponseEntity.ok(orderItems);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 查询包含商品信息的订单项
     */
    @GetMapping("/{id}/with-product")
    public ResponseEntity<OrderItem> getByIdWithProduct(@PathVariable Long id) {
        try {
            OrderItem orderItem = orderItemService.getByIdWithProduct(id);
            if (orderItem == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(orderItem);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据订单ID查询包含商品信息的订单项列表
     */
    @GetMapping("/order/{orderId}/with-products")
    public ResponseEntity<List<OrderItem>> getByOrderIdWithProducts(@PathVariable Long orderId) {
        try {
            List<OrderItem> orderItems = orderItemService.getByOrderIdWithProducts(orderId);
            return ResponseEntity.ok(orderItems);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 计算订单总金额
     */
    @GetMapping("/order/{orderId}/total-amount")
    public ResponseEntity<BigDecimal> calculateOrderTotalAmount(@PathVariable Long orderId) {
        try {
            BigDecimal totalAmount = orderItemService.calculateOrderTotalAmount(orderId);
            return ResponseEntity.ok(totalAmount);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    /**
     * 验证订单项是否存在
     */
    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        try {
            boolean exists = orderItemService.exists(id);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    /**
     * 根据订单ID和商品ID查询订单项
     */
    @GetMapping("/order/{orderId}/product/{productId}")
    public ResponseEntity<OrderItem> getByOrderIdAndProductId(
            @PathVariable Long orderId,
            @PathVariable Integer productId) {
        try {
            OrderItem orderItem = orderItemService.getByOrderIdAndProductId(orderId, productId);
            if (orderItem == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(orderItem);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 重新计算订单项金额
     */
    @PostMapping("/{orderItemId}/recalculate")
    public ResponseEntity<?> recalculateOrderItemAmount(
            @PathVariable Long orderItemId,
            @RequestParam BigDecimal newPrice) {
        try {
            int result = orderItemService.recalculateOrderItemAmount(orderItemId, newPrice);
            if (result > 0) {
                return ResponseEntity.ok("订单项金额重新计算成功");
            } else {
                return ResponseEntity.badRequest().body("订单项金额重新计算失败");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }




}