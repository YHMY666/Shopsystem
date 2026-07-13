package edu.fdzcxy.shop.mapper;

import edu.fdzcxy.shop.entity.Order;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 根据ID查询订单
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE id = #{id}")
    @Results(id = "orderResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "order_no", property = "orderNo"),
            @Result(column = "user_id", property = "userId"),
            @Result(column = "total_amount", property = "totalAmount"),
            @Result(column = "status", property = "status"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "updated_time", property = "updatedTime")
    })
    Order selectById(Long id);

    /**
     * 根据订单号查询订单
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE order_no = #{orderNo}")
    @ResultMap("orderResultMap")
    Order selectByOrderNo(String orderNo);

    /**
     * 根据用户ID查询订单列表
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE user_id = #{userId} ORDER BY created_time DESC")
    @ResultMap("orderResultMap")
    List<Order> selectByUserId(Integer userId);

    /**
     * 根据状态查询订单列表
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE status = #{status} ORDER BY created_time DESC")
    @ResultMap("orderResultMap")
    List<Order> selectByStatus(Integer status);

    /**
     * 查询所有订单
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` ORDER BY created_time DESC")
    @ResultMap("orderResultMap")
    List<Order> selectAll();

    /**
     * 插入订单
     */
    @Insert("INSERT INTO `orders` (order_no, user_id, total_amount, status) " +
            "VALUES (#{orderNo}, #{userId}, #{totalAmount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    /**
     * 更新订单信息
     */
    @Update("UPDATE `orders` SET order_no = #{orderNo}, user_id = #{userId}, total_amount = #{totalAmount}, " +
            "status = #{status} WHERE id = #{id}")
    int update(Order order);

    /**
     * 更新订单状态
     */
    @Update("UPDATE `orders` SET status = #{status}, updated_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新订单金额
     */
    @Update("UPDATE `orders` SET total_amount = #{totalAmount}, updated_time = NOW() WHERE id = #{id}")
    int updateTotalAmount(@Param("id") Long id, @Param("totalAmount") BigDecimal totalAmount);

    /**
     * 根据ID删除订单
     */
    @Delete("DELETE FROM `orders` WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据用户ID删除订单
     */
    @Delete("DELETE FROM `orders` WHERE user_id = #{userId}")
    int deleteByUserId(Integer userId);

    /**
     * 批量更新订单状态
     */
    @Update({
            "<script>",
            "UPDATE `orders` SET status = #{status}, updated_time = NOW() WHERE id IN",
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>",
            "#{id}",
            "</foreach>",
            "</script>"
    })
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);

    /**
     * 分页查询订单
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` ORDER BY created_time DESC LIMIT #{offset}, #{pageSize}")
    @ResultMap("orderResultMap")
    List<Order> selectByPage(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    /**
     * 根据用户ID和状态查询订单
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE user_id = #{userId} AND status = #{status} ORDER BY created_time DESC")
    @ResultMap("orderResultMap")
    List<Order> selectByUserIdAndStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    /**
     * 查询包含订单项信息的完整订单
     */
    @Select("SELECT o.*, oi.id as item_id, oi.product_id, oi.product_name, oi.product_price, oi.quantity, oi.created_time as item_created_time " +
            "FROM `orders` o LEFT JOIN order_items oi ON o.id = oi.order_id " +
            "WHERE o.id = #{id}")
    @Results(id = "orderWithItemsResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "order_no", property = "orderNo"),
            @Result(column = "user_id", property = "userId"),
            @Result(column = "total_amount", property = "totalAmount"),
            @Result(column = "status", property = "status"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "updated_time", property = "updatedTime"),
            @Result(column = "id", property = "orderItems", many = @Many(select = "edu.fdzcxy.shop.mapper.OrderItemMapper.selectByOrderId"))
    })
    Order selectByIdWithItems(Long id);

    /**
     * 根据用户ID查询包含订单项的完整订单列表
     */
    @Select("SELECT id, order_no, user_id, total_amount, status, created_time, updated_time " +
            "FROM `orders` WHERE user_id = #{userId} ORDER BY created_time DESC")
    @Results({
            @Result(column = "id", property = "id", id = true),
            @Result(column = "order_no", property = "orderNo"),
            @Result(column = "user_id", property = "userId"),
            @Result(column = "total_amount", property = "totalAmount"),
            @Result(column = "status", property = "status"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "updated_time", property = "updatedTime"),
            @Result(column = "id", property = "orderItems", many = @Many(select = "edu.fdzcxy.shop.mapper.OrderItemMapper.selectByOrderId"))
    })
    List<Order> selectByUserIdWithItems(Integer userId);

    /**
     * 统计订单数量
     */
    @Select("SELECT COUNT(*) FROM `orders`")
    Long countAll();

    /**
     * 根据状态统计订单数量
     */
    @Select("SELECT COUNT(*) FROM `orders` WHERE status = #{status}")
    Long countByStatus(Integer status);

    /**
     * 统计用户订单数量
     */
    @Select("SELECT COUNT(*) FROM `orders` WHERE user_id = #{userId}")
    Long countByUserId(Integer userId);

    /**
     * 获取订单金额统计
     */
    @Select("SELECT SUM(total_amount) FROM `orders` WHERE status = #{status}")
    BigDecimal getTotalAmountByStatus(Integer status);

    /**
     * 获取用户总消费金额
     */
    @Select("SELECT SUM(total_amount) FROM `orders` WHERE user_id = #{userId} AND status IN (1, 2, 3)")
    BigDecimal getUserTotalConsumption(Integer userId);


}