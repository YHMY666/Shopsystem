package edu.fdzcxy.shop.mapper;

import edu.fdzcxy.shop.entity.OrderItem;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderItemMapper {

    /**
     * 根据ID查询订单项
     */
    @Select("SELECT id, order_id, product_id, product_name, product_price, quantity, created_time " +
            "FROM order_items WHERE id = #{id}")
    @Results(id = "orderItemResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "order_id", property = "orderId"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "product_name", property = "productName"),
            @Result(column = "product_price", property = "productPrice"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "created_time", property = "createdTime")
    })
    OrderItem selectById(Long id);

    /**
     * 根据订单ID查询所有订单项
     */
    @Select("SELECT id, order_id, product_id, product_name, product_price, quantity, created_time " +
            "FROM order_items WHERE order_id = #{orderId}")
    @ResultMap("orderItemResultMap")
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 根据商品ID查询订单项
     */
    @Select("SELECT id, order_id, product_id, product_name, product_price, quantity, created_time " +
            "FROM order_items WHERE product_id = #{productId}")
    @ResultMap("orderItemResultMap")
    List<OrderItem> selectByProductId(Integer productId);

    /**
     * 插入订单项
     */
    @Insert("INSERT INTO order_items (order_id, product_id, product_name, product_price, quantity) " +
            "VALUES (#{orderId}, #{productId}, #{productName}, #{productPrice}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderItem orderItem);

    /**
     * 批量插入订单项
     */
    @Insert({
            "<script>",
            "INSERT INTO order_items (order_id, product_id, product_name, product_price, quantity) VALUES ",
            "<foreach collection='orderItems' item='item' separator=','>",
            "(#{item.orderId}, #{item.productId}, #{item.productName}, #{item.productPrice}, #{item.quantity})",
            "</foreach>",
            "</script>"
    })
    int batchInsert(@Param("orderItems") List<OrderItem> orderItems);

    /**
     * 更新订单项数量
     */
    @Update("UPDATE order_items SET quantity = #{quantity} WHERE id = #{id}")
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 根据ID删除订单项
     */
    @Delete("DELETE FROM order_items WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据订单ID删除所有订单项
     */
    @Delete("DELETE FROM order_items WHERE order_id = #{orderId}")
    int deleteByOrderId(Long orderId);

    /**
     * 根据订单ID列表批量删除订单项
     */
    @Delete({
            "<script>",
            "DELETE FROM order_items WHERE order_id IN",
            "<foreach collection='orderIds' item='orderId' open='(' separator=',' close=')'>",
            "#{orderId}",
            "</foreach>",
            "</script>"
    })
    int batchDeleteByOrderIds(@Param("orderIds") List<Long> orderIds);

    /**
     * 统计订单中商品数量
     */
    @Select("SELECT COUNT(*) FROM order_items WHERE order_id = #{orderId}")
    int countByOrderId(Long orderId);

    /**
     * 根据订单ID列表查询所有订单项
     */
    @Select({
            "<script>",
            "SELECT id, order_id, product_id, product_name, product_price, quantity, created_time ",
            "FROM order_items WHERE order_id IN",
            "<foreach collection='orderIds' item='orderId' open='(' separator=',' close=')'>",
            "#{orderId}",
            "</foreach>",
            "ORDER BY created_time DESC",
            "</script>"
    })
    @ResultMap("orderItemResultMap")
    List<OrderItem> selectByOrderIds(@Param("orderIds") List<Long> orderIds);

    /**
     * 查询包含关联商品信息的订单项（需要联表查询）
     */
    @Select("SELECT oi.*, p.name as product_name, p.price as product_price, p.image as product_image, p.status as product_status " +
            "FROM order_items oi LEFT JOIN product p ON oi.product_id = p.id " +
            "WHERE oi.id = #{id}")
    @Results(id = "orderItemWithProductResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "order_id", property = "orderId"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "product_name", property = "productName"),
            @Result(column = "product_price", property = "productPrice"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "product_id", property = "product.id"),
            @Result(column = "product_name", property = "product.name"),
            @Result(column = "product_price", property = "product.price"),
            @Result(column = "product_image", property = "product.image"),
            @Result(column = "product_status", property = "product.status")
    })
    OrderItem selectByIdWithProduct(Long id);

    /**
     * 根据订单ID查询包含商品信息的订单项列表
     */
    @Select("SELECT oi.*, p.name as product_name, p.price as product_price, p.image as product_image, p.status as product_status " +
            "FROM order_items oi LEFT JOIN product p ON oi.product_id = p.id " +
            "WHERE oi.order_id = #{orderId}")
    @ResultMap("orderItemWithProductResultMap")
    List<OrderItem> selectByOrderIdWithProducts(Long orderId);

    /**
     * 计算订单总金额
     */
    @Select("SELECT SUM(product_price * quantity) FROM order_items WHERE order_id = #{orderId}")
    BigDecimal calculateOrderTotalAmount(Long orderId);


}