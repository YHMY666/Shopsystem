package edu.fdzcxy.shop.mapper;

import edu.fdzcxy.shop.entity.Product;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductMapper {

    /**
     * 根据ID查询商品
     */
    @Select("SELECT id, name, price, stock, image, status, created_time, updated_time FROM product WHERE id = #{id}")
    @Results(id = "productResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "name", property = "name"),
            @Result(column = "price", property = "price"),
            @Result(column = "stock", property = "stock"),
            @Result(column = "image", property = "image"),
            @Result(column = "status", property = "status"),
            @Result(column = "created_time", property = "createdTime"),
            @Result(column = "updated_time", property = "updatedTime")
    })
    Product selectById(Integer id);

    /**
     * 查询所有商品
     */
    @Select("SELECT id, name, price, stock, image, status, created_time, updated_time FROM product")
    @ResultMap("productResultMap")
    List<Product> selectAll();

    /**
     * 根据状态查询商品
     */
    @Select("SELECT id, name, price, stock, image, status, created_time, updated_time FROM product WHERE status = #{status}")
    @ResultMap("productResultMap")
    List<Product> selectByStatus(Boolean status);

    /**
     * 根据商品名称模糊查询
     */
    @Select("SELECT id, name, price, stock, image, status, created_time, updated_time FROM product WHERE name LIKE CONCAT('%', #{name}, '%')")
    @ResultMap("productResultMap")
    List<Product> selectByName(String name);

    /**
     * 插入商品
     */
    @Insert("INSERT INTO product (name, price, stock, image, status) " +
            "VALUES (#{name}, #{price}, #{stock}, #{image}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    /**
     * 更新商品信息
     */
    @Update("UPDATE product SET name = #{name}, price = #{price}, stock = #{stock}, image = #{image}, " +
            "status = #{status} WHERE id = #{id}")
    int update(Product product);

    /**
     * 根据ID删除商品
     */
    @Delete("DELETE FROM product WHERE id = #{id}")
    int deleteById(Integer id);

    /**
     * 更新商品库存
     */
    @Update("UPDATE product SET stock = #{stock}, updated_time = NOW() WHERE id = #{id}")
    int updateStock(@Param("id") Integer id, @Param("stock") Integer stock);


    /**
     * 分页查询商品
     */
    @Select("SELECT id, name, price, stock, image, status, created_time, updated_time FROM product " +
            "WHERE status = true ORDER BY created_time DESC LIMIT #{offset}, #{pageSize}")
    @ResultMap("productResultMap")
    List<Product> selectByPage(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    /**
     * 统计商品总数
     */
    @Select("SELECT COUNT(*) FROM product WHERE status = true")
    Long countActiveProducts();


}