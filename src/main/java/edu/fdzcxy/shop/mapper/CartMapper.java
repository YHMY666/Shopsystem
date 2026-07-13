package edu.fdzcxy.shop.mapper;

import edu.fdzcxy.shop.entity.Cart;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CartMapper {

    /**
     * 根据ID查询购物车项
     */
    @Select("SELECT id, user_id, product_id, quantity, created_time FROM cart WHERE id = #{id}")
    @Results(id = "cartResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "user_id", property = "userId"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "created_time", property = "createdTime")
    })
    Cart selectById(Integer id);

    /**
     * 根据用户ID查询购物车列表
     */
    @Select("SELECT id, user_id, product_id, quantity, created_time FROM cart WHERE user_id = #{userId} ORDER BY created_time DESC")
    @ResultMap("cartResultMap")
    List<Cart> selectByUserId(Integer userId);

    /**
     * 根据用户ID和商品ID查询购物车项
     */
    @Select("SELECT id, user_id, product_id, quantity, created_time FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    @ResultMap("cartResultMap")
    Cart selectByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * 插入购物车项
     */
    @Insert("INSERT INTO cart (user_id, product_id, quantity) " +
            "VALUES (#{userId}, #{productId}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Cart cart);

    /**
     * 更新购物车项数量
     */
    @Update("UPDATE cart SET quantity = #{quantity} WHERE id = #{id}")
    int updateQuantity(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 增加购物车项数量
     */
    @Update("UPDATE cart SET quantity = quantity + #{quantity} WHERE id = #{id}")
    int increaseQuantity(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 减少购物车项数量
     */
    @Update("UPDATE cart SET quantity = quantity - #{quantity} WHERE id = #{id}")
    int decreaseQuantity(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 根据ID删除购物车项
     */
    @Delete("DELETE FROM cart WHERE id = #{id}")
    int deleteById(Integer id);

    /**
     * 根据用户ID删除所有购物车项
     */
    @Delete("DELETE FROM cart WHERE user_id = #{userId}")
    int deleteByUserId(Integer userId);

    /**
     * 根据用户ID和商品ID删除购物车项
     */
    @Delete("DELETE FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    int deleteByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * 批量删除购物车项
     */
    @Delete({
            "<script>",
            "DELETE FROM cart WHERE id IN",
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>",
            "#{id}",
            "</foreach>",
            "</script>"
    })
    int batchDelete(@Param("ids") List<Integer> ids);

    /**
     * 清空用户购物车中选中的商品
     */
    @Delete({
            "<script>",
            "DELETE FROM cart WHERE user_id = #{userId} AND product_id IN",
            "<foreach collection='productIds' item='productId' open='(' separator=',' close=')'>",
            "#{productId}",
            "</foreach>",
            "</script>"
    })
    int clearSelectedItems(@Param("userId") Integer userId, @Param("productIds") List<Integer> productIds);

    /**
     * 查询包含商品信息的购物车项
     */
    @Select("SELECT c.*, p.name as product_name, p.price as product_price, p.image as product_image, p.stock as product_stock, p.status as product_status " +
            "FROM cart c LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.id = #{id}")
    @Results(id = "cartWithProductResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "user_id", property = "userId"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "product_id", property = "product.id"),
            @Result(column = "product_name", property = "product.name"),
            @Result(column = "product_price", property = "product.price"),
            @Result(column = "product_image", property = "product.image"),
            @Result(column = "product_stock", property = "product.stock"),
            @Result(column = "product_status", property = "product.status")
    })
    Cart selectByIdWithProduct(Integer id);

    /**
     * 查询用户购物车包含商品信息的完整列表
     */
    @Select("SELECT c.*, p.name as product_name, p.price as product_price, p.image as product_image, p.stock as product_stock, p.status as product_status " +
            "FROM cart c LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} ORDER BY c.created_time DESC")
    @ResultMap("cartWithProductResultMap")
    List<Cart> selectByUserIdWithProducts(Integer userId);

    /**
     * 统计用户购物车商品数量
     */
    @Select("SELECT COUNT(*) FROM cart WHERE user_id = #{userId}")
    int countByUserId(Integer userId);

    /**
     * 统计用户购物车商品总件数
     */
    @Select("SELECT SUM(quantity) FROM cart WHERE user_id = #{userId}")
    Integer sumQuantityByUserId(Integer userId);

    /**
     * 检查商品是否已在购物车中
     */
    @Select("SELECT COUNT(*) FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    int existsByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * 获取用户购物车总金额
     */
    @Select("SELECT SUM(p.price * c.quantity) FROM cart c " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} AND p.status = true")
    BigDecimal getCartTotalAmount(Integer userId);

    /**
     * 更新购物车项创建时间（用于调整排序）
     */
    @Update("UPDATE cart SET created_time = #{createdTime} WHERE id = #{id}")
    int updateCreatedTime(@Param("id") Integer id, @Param("createdTime") LocalDateTime createdTime);

    /**
     * 批量更新购物车项数量
     */
    @Update({
            "<script>",
            "<foreach collection='cartItems' item='item' separator=';'>",
            "UPDATE cart SET quantity = #{item.quantity} WHERE id = #{item.id}",
            "</foreach>",
            "</script>"
    })
    int batchUpdateQuantity(@Param("cartItems") List<Cart> cartItems);

    /**
     * 获取用户购物车中有效的商品列表（商品状态正常且库存充足）
     */
    @Select("SELECT c.*, p.name as product_name, p.price as product_price, p.image as product_image, p.stock as product_stock " +
            "FROM cart c LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} AND p.status = true AND p.stock >= c.quantity " +
            "ORDER BY c.created_time DESC")
    @ResultMap("cartWithProductResultMap")
    List<Cart> selectValidItemsByUserId(Integer userId);
}