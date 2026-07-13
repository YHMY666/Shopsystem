package edu.fdzcxy.shop.mapper;

import edu.fdzcxy.shop.entity.User;
import org.apache.ibatis.annotations.*;


import java.util.List;

@Mapper
public interface UserMapper {


        // 插入用户
        @Insert("INSERT INTO users (username, password, email, phone, role, status) " +
                "VALUES (#{username}, #{password}, #{email}, #{phone}, #{role}, #{status})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(User user);

        // 根据ID删除用户
        @Delete("DELETE FROM users WHERE id = #{id}")
        int deleteById(Integer id);

        // 更新用户信息
        @Update("UPDATE users SET username=#{username}, email=#{email}, phone=#{phone}, " +
                "role=#{role}, status=#{status}, password=#{password}, updated_time=NOW() WHERE id=#{id}")
        int update(User user);


        // 根据ID查询用户
        @Select("SELECT * FROM users WHERE id = #{id}")
        User selectById(Integer id);

        // 根据用户名查询用户
        @Select("SELECT * FROM users WHERE username = #{username}")
        User selectByUsername(String username);

        // 根据邮箱查询用户
        @Select("SELECT * FROM users WHERE email = #{email}")
        User selectByEmail(String email);

        // 查询所有用户
        @Select("SELECT * FROM users")
        List<User> selectAll();

        // 根据角色查询用户
        @Select("SELECT * FROM users WHERE role = #{role}")
        List<User> selectByRole(String role);

        // 根据状态查询用户
        @Select("SELECT * FROM users WHERE status = #{status}")
        List<User> selectByStatus(Boolean status);

        // 检查用户名是否存在
        @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
        int countByUsername(String username);

        // 检查邮箱是否存在
        @Select("SELECT COUNT(*) FROM users WHERE email = #{email}")
        int countByEmail(String email);

}
