package edu.fdzcxy.shop.service;
import edu.fdzcxy.shop.entity.User;
import edu.fdzcxy.shop.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    @Autowired
    private UserMapper userMapper;

    // 创建用户
    public boolean createUser(User user) {
        // 检查用户名和邮箱是否已存在
        if (userMapper.countByUsername(user.getUsername()) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        if (userMapper.countByEmail(user.getEmail()) > 0) {
            throw new RuntimeException("邮箱已存在");
        }

        // 设置默认值
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }
        if (user.getStatus() == null) {
            user.setStatus(true);
        }

        return userMapper.insert(user) > 0;
    }

    // 根据ID删除用户
    public boolean deleteUser(Integer id) {
        return userMapper.deleteById(id) > 0;
    }

    // 更新用户信息
    public boolean updateUser(User user) {
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查用户名和邮箱是否被其他用户使用
        if (!existingUser.getUsername().equals(user.getUsername()) &&
                userMapper.countByUsername(user.getUsername()) > 0) {
            throw new RuntimeException("用户名已被其他用户使用");
        }
        if (!existingUser.getEmail().equals(user.getEmail()) &&
                userMapper.countByEmail(user.getEmail()) > 0) {
            throw new RuntimeException("邮箱已被其他用户使用");
        }

        return userMapper.update(user) > 0;
    }


    // 根据ID查询用户
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }

    // 根据用户名查询用户
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    // 查询所有用户
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    // 根据角色查询用户
    public List<User> getUsersByRole(String role) {
        return userMapper.selectByRole(role);
    }

    // 根据状态查询用户
    public List<User> getUsersByStatus(Boolean status) {
        return userMapper.selectByStatus(status);
    }

    // 验证用户登录
    public User validateLogin(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && user.getPassword().equals(password) && user.getStatus()) {
            return user;
        }
        return null;
    }
}
