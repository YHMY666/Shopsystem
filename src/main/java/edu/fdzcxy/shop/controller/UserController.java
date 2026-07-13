package edu.fdzcxy.shop.controller;


import edu.fdzcxy.shop.config.jwt.JwtTokenProvider;
import edu.fdzcxy.shop.dto.AuthResponse;
import edu.fdzcxy.shop.dto.LoginRequest;
import edu.fdzcxy.shop.entity.User;
import edu.fdzcxy.shop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        User user = userService.validateLogin(username, password);

        if (user != null) {
            if (!user.getStatus()) {
                return ResponseEntity.badRequest().body(
                        new AuthResponse(false, "账户已被禁用", null, null)
                );
            }

            String token = jwtTokenProvider.generateToken(
                    user.getId(),
                    user.getUsername(),
                    user.getRole().toUpperCase()
            );

            return ResponseEntity.ok(
                    new AuthResponse(true, "登录成功", token, user)
            );
        } else {
            return ResponseEntity.badRequest().body(
                    new AuthResponse(false, "用户名或密码错误", null, null)
            );
        }
    }

    // 添加注册接口
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // 设置默认角色和状态
            user.setRole("USER"); // 默认注册为买家
            user.setStatus(true);

            boolean result = userService.createUser(user);
            if (result) {
                // 注册成功后自动登录
                String token = jwtTokenProvider.generateToken(
                        user.getId(),
                        user.getUsername(),
                        user.getRole().toUpperCase()
                );

                return ResponseEntity.ok(
                        new AuthResponse(true, "注册成功", token, user)
                );
            } else {
                return ResponseEntity.badRequest().body(
                        new AuthResponse(false, "注册失败", null, null)
                );
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    new AuthResponse(false, e.getMessage(), null, null)
            );
        }
    }

    @Autowired
    private UserService userService;

    // 创建用户
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            boolean result = userService.createUser(user);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", result ? "用户创建成功" : "用户创建失败");
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 根据ID获取用户
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        Map<String, Object> response = new HashMap<>();
        if (user != null) {
            response.put("success", true);
            response.put("data", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.notFound().build();
        }
    }

    // 获取所有用户
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.getAllUsers();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("total", users.size());
        return ResponseEntity.ok(response);
    }

    // 更新用户信息
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Integer id, @RequestBody User user) {
        try {
            user.setId(id);
            boolean result = userService.updateUser(user);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", result ? "用户更新成功" : "用户更新失败");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }



    // 删除用户
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        boolean result = userService.deleteUser(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "用户删除成功" : "用户删除失败");
        return ResponseEntity.ok(response);
    }



    // 根据角色查询用户
    @GetMapping("/role/{role}")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        List<User> users = userService.getUsersByRole(role);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("total", users.size());
        return ResponseEntity.ok(response);
    }

    // 根据状态查询用户
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getUsersByStatus(@PathVariable Boolean status) {
        List<User> users = userService.getUsersByStatus(status);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("total", users.size());
        return ResponseEntity.ok(response);
    }

    // 根据用户名查询用户
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);
        Map<String, Object> response = new HashMap<>();
        if (user != null) {
            response.put("success", true);
            response.put("data", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.notFound().build();
        }
    }
}
