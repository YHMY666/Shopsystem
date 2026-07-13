package edu.fdzcxy.shop.config.jwt;

import edu.fdzcxy.shop.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("userSecurity")
public class UserSecurity {

    /**
     * 检查当前认证用户是否可以访问指定用户ID的资源
     */
    public boolean checkUserId(Authentication authentication, Integer id) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        // 如果principal是User对象
        if (principal instanceof User) {
            User user = (User) principal;
            // 用户只能访问自己的资源，或者管理员可以访问所有资源
            return user.getId().equals(id) || hasAdminRole(authentication);
        }

        return false;
    }

    /**
     * 检查用户是否有管理员角色
     */
    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority ->
                        grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
    }
}