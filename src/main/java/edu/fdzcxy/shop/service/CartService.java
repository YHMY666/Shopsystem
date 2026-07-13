package edu.fdzcxy.shop.service;

import edu.fdzcxy.shop.entity.Cart;
import edu.fdzcxy.shop.mapper.CartMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车服务实现类
 */

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    public Cart getCartItemById(Integer id) {
        try {
            return cartMapper.selectById(id);
        } catch (Exception e) {

            throw new RuntimeException("查询购物车项失败", e);
        }
    }


    public List<Cart> getCartByUserId(Integer userId) {
        try {
            return cartMapper.selectByUserId(userId);
        } catch (Exception e) {

            throw new RuntimeException("查询购物车列表失败", e);
        }
    }


    @Transactional
    public boolean addToCart(Integer userId, Integer productId, Integer quantity) {
        try {
            // 检查商品是否已在购物车中
            Cart existingCartItem = cartMapper.selectByUserIdAndProductId(userId, productId);

            if (existingCartItem != null) {
                // 如果已存在，增加数量
                return cartMapper.increaseQuantity(existingCartItem.getId(), quantity) > 0;
            } else {
                // 如果不存在，创建新的购物车项
                Cart cart = new Cart();
                cart.setUserId(userId);
                cart.setProductId(productId);
                cart.setQuantity(quantity);
                cart.setCreatedTime(LocalDateTime.now());

                return cartMapper.insert(cart) > 0;
            }
        } catch (Exception e) {

            throw new RuntimeException("添加商品到购物车失败", e);
        }
    }


    @Transactional
    public boolean updateQuantity(Integer id, Integer quantity) {
        try {
            if (quantity <= 0) {
                // 如果数量小于等于0，删除该购物车项
                return cartMapper.deleteById(id) > 0;
            }
            return cartMapper.updateQuantity(id, quantity) > 0;
        } catch (Exception e) {

            throw new RuntimeException("更新购物车数量失败", e);
        }
    }

    @Transactional
    public boolean increaseQuantity(Integer id, Integer quantity) {
        try {
            return cartMapper.increaseQuantity(id, quantity) > 0;
        } catch (Exception e) {

            throw new RuntimeException("增加购物车数量失败", e);
        }
    }


    @Transactional
    public boolean decreaseQuantity(Integer id, Integer quantity) {
        try {
            // 先查询当前数量
            Cart cartItem = cartMapper.selectById(id);
            if (cartItem != null && cartItem.getQuantity() <= quantity) {
                // 如果减少后数量小于等于0，删除该购物车项
                return cartMapper.deleteById(id) > 0;
            }
            return cartMapper.decreaseQuantity(id, quantity) > 0;
        } catch (Exception e) {

            throw new RuntimeException("减少购物车数量失败", e);
        }
    }


    @Transactional
    public boolean removeCartItem(Integer id) {
        try {
            return cartMapper.deleteById(id) > 0;
        } catch (Exception e) {

            throw new RuntimeException("删除购物车项失败", e);
        }
    }


    @Transactional
    public boolean clearCart(Integer userId) {
        try {
            return cartMapper.deleteByUserId(userId) > 0;
        } catch (Exception e) {

            throw new RuntimeException("清空购物车失败", e);
        }
    }


    @Transactional
    public boolean removeCartItemByProduct(Integer userId, Integer productId) {
        try {
            return cartMapper.deleteByUserIdAndProductId(userId, productId) > 0;
        } catch (Exception e) {

            throw new RuntimeException("删除购物车项失败", e);
        }
    }


    @Transactional
    public boolean batchRemoveCartItems(List<Integer> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return true;
            }
            return cartMapper.batchDelete(ids) > 0;
        } catch (Exception e) {

            throw new RuntimeException("批量删除购物车项失败", e);
        }
    }

    @Transactional
    public boolean clearSelectedItems(Integer userId, List<Integer> productIds) {
        try {
            if (productIds == null || productIds.isEmpty()) {
                return true;
            }
            return cartMapper.clearSelectedItems(userId, productIds) > 0;
        } catch (Exception e) {

            throw new RuntimeException("清空选中商品失败", e);
        }
    }


    public Cart getCartItemWithProduct(Integer id) {
        try {
            return cartMapper.selectByIdWithProduct(id);
        } catch (Exception e) {

            throw new RuntimeException("查询购物车项详情失败", e);
        }
    }


    public List<Cart> getCartWithProducts(Integer userId) {
        try {
            return cartMapper.selectByUserIdWithProducts(userId);
        } catch (Exception e) {

            throw new RuntimeException("查询购物车详情失败", e);
        }
    }

    public int sumCartItemsQuantity(Integer userId) {
        try {
            Integer result = cartMapper.sumQuantityByUserId(userId);
            return result != null ? result : 0;
        } catch (Exception e) {

            throw new RuntimeException("统计购物车商品总件数失败", e);
        }
    }


    public boolean isProductInCart(Integer userId, Integer productId) {
        try {
            return cartMapper.existsByUserIdAndProductId(userId, productId) > 0;
        } catch (Exception e) {

            throw new RuntimeException("检查商品是否在购物车中失败", e);
        }
    }

    public BigDecimal getCartTotalAmount(Integer userId) {
        try {
            BigDecimal result = cartMapper.getCartTotalAmount(userId);
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {

            throw new RuntimeException("计算购物车总金额失败", e);
        }
    }


    @Transactional
    public boolean updateCartItemCreatedTime(Integer id, LocalDateTime createdTime) {
        try {
            return cartMapper.updateCreatedTime(id, createdTime) > 0;
        } catch (Exception e) {

            throw new RuntimeException("更新购物车项创建时间失败", e);
        }
    }


    @Transactional
    public boolean batchUpdateCartItems(List<Cart> cartItems) {
        try {
            if (cartItems == null || cartItems.isEmpty()) {
                return true;
            }
            return cartMapper.batchUpdateQuantity(cartItems) > 0;
        } catch (Exception e) {

            throw new RuntimeException("批量更新购物车项失败", e);
        }
    }


    public List<Cart> getValidCartItems(Integer userId) {
        try {
            return cartMapper.selectValidItemsByUserId(userId);
        } catch (Exception e) {

            throw new RuntimeException("查询有效购物车项失败", e);
        }
    }
}