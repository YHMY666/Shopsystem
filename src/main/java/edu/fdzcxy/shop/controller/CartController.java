package edu.fdzcxy.shop.controller;

import edu.fdzcxy.shop.entity.Cart;
import edu.fdzcxy.shop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 根据ID获取购物车项
     */
    @GetMapping("/item/{id}")
    public ResponseEntity<Cart> getCartItemById(@PathVariable Integer id) {
        Cart cartItem = cartService.getCartItemById(id);
        return ResponseEntity.ok(cartItem);
    }

    /**
     * 根据用户ID获取购物车列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Cart>> getCartByUserId(@PathVariable Integer userId) {
        List<Cart> cartItems = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cartItems);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public ResponseEntity<Boolean> addToCart(@RequestParam Integer userId,
                                             @RequestParam Integer productId,
                                             @RequestParam Integer quantity) {
        boolean result = cartService.addToCart(userId, productId, quantity);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/quantity/{id}")
    public ResponseEntity<Boolean> updateQuantity(@PathVariable Integer id,
                                                  @RequestParam Integer quantity) {
        boolean result = cartService.updateQuantity(id, quantity);
        return ResponseEntity.ok(result);
    }

    /**
     * 增加购物车商品数量
     */
    @PutMapping("/increase/{id}")
    public ResponseEntity<Boolean> increaseQuantity(@PathVariable Integer id,
                                                    @RequestParam Integer quantity) {
        boolean result = cartService.increaseQuantity(id, quantity);
        return ResponseEntity.ok(result);
    }

    /**
     * 减少购物车商品数量
     */
    @PutMapping("/decrease/{id}")
    public ResponseEntity<Boolean> decreaseQuantity(@PathVariable Integer id,
                                                    @RequestParam Integer quantity) {
        boolean result = cartService.decreaseQuantity(id, quantity);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除购物车项
     */
    @DeleteMapping("/item/{id}")
    public ResponseEntity<Boolean> removeCartItem(@PathVariable Integer id) {
        boolean result = cartService.removeCartItem(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 清空用户购物车
     */
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<Boolean> clearCart(@PathVariable Integer userId) {
        boolean result = cartService.clearCart(userId);
        return ResponseEntity.ok(result);
    }

    /**
     * 根据商品ID删除购物车项
     */
    @DeleteMapping("/product")
    public ResponseEntity<Boolean> removeCartItemByProduct(@RequestParam Integer userId,
                                                           @RequestParam Integer productId) {
        boolean result = cartService.removeCartItemByProduct(userId, productId);
        return ResponseEntity.ok(result);
    }

    /**
     * 批量删除购物车项
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> batchRemoveCartItems(@RequestBody List<Integer> ids) {
        boolean result = cartService.batchRemoveCartItems(ids);
        return ResponseEntity.ok(result);
    }

    /**
     * 清空选中商品
     */
    @DeleteMapping("/clear-selected/{userId}")
    public ResponseEntity<Boolean> clearSelectedItems(@PathVariable Integer userId,
                                                      @RequestBody List<Integer> productIds) {
        boolean result = cartService.clearSelectedItems(userId, productIds);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取购物车项详情（包含商品信息）
     */
    @GetMapping("/item-with-product/{id}")
    public ResponseEntity<Cart> getCartItemWithProduct(@PathVariable Integer id) {
        Cart cartItem = cartService.getCartItemWithProduct(id);
        return ResponseEntity.ok(cartItem);
    }

    /**
     * 获取购物车详情（包含商品信息）
     */
    @GetMapping("/with-products/{userId}")
    public ResponseEntity<List<Cart>> getCartWithProducts(@PathVariable Integer userId) {
        List<Cart> cartItems = cartService.getCartWithProducts(userId);
        return ResponseEntity.ok(cartItems);
    }


    /**
     * 统计购物车商品总件数
     */
    @GetMapping("/sum-quantity/{userId}")
    public ResponseEntity<Integer> sumCartItemsQuantity(@PathVariable Integer userId) {
        int sum = cartService.sumCartItemsQuantity(userId);
        return ResponseEntity.ok(sum);
    }

    /**
     * 检查商品是否在购物车中
     */
    @GetMapping("/check")
    public ResponseEntity<Boolean> isProductInCart(@RequestParam Integer userId,
                                                   @RequestParam Integer productId) {
        boolean exists = cartService.isProductInCart(userId, productId);
        return ResponseEntity.ok(exists);
    }

    /**
     * 计算购物车总金额
     */
    @GetMapping("/total-amount/{userId}")
    public ResponseEntity<BigDecimal> getCartTotalAmount(@PathVariable Integer userId) {
        BigDecimal totalAmount = cartService.getCartTotalAmount(userId);
        return ResponseEntity.ok(totalAmount);
    }

    /**
     * 更新购物车项创建时间
     */
    @PutMapping("/created-time/{id}")
    public ResponseEntity<Boolean> updateCartItemCreatedTime(@PathVariable Integer id,
                                                             @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdTime) {
        boolean result = cartService.updateCartItemCreatedTime(id, createdTime);
        return ResponseEntity.ok(result);
    }

    /**
     * 批量更新购物车项
     */
    @PutMapping("/batch-update")
    public ResponseEntity<Boolean> batchUpdateCartItems(@RequestBody List<Cart> cartItems) {
        boolean result = cartService.batchUpdateCartItems(cartItems);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取有效购物车项
     */
    @GetMapping("/valid-items/{userId}")
    public ResponseEntity<List<Cart>> getValidCartItems(@PathVariable Integer userId) {
        List<Cart> cartItems = cartService.getValidCartItems(userId);
        return ResponseEntity.ok(cartItems);
    }
}