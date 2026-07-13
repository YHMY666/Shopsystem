package edu.fdzcxy.shop.config;

import edu.fdzcxy.shop.config.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class    SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // 公开接口 - 放行登录和注册
                .antMatchers("/api/users/login", "/api/users/register").permitAll()


                // 用户接口：用户可以查看和修改自己的信息
                .antMatchers(HttpMethod.GET, "/api/users/{id}").access("@userSecurity.checkUserId(authentication,#id)")
                .antMatchers(HttpMethod.PUT, "/api/users/{id}").access("@userSecurity.checkUserId(authentication,#id)")

                // 管理员接口 - 其他用户相关操作需要管理员权限
                .antMatchers("/api/users/**","/api/products/**").hasRole("ADMIN")

                // 其他接口权限
                .antMatchers("/api/users/**").hasRole("ADMIN")
                .antMatchers("/api/orders/**").hasAnyRole("ADMIN", "USER", "CUSTOMER")
                .antMatchers("/api/products/**").hasAnyRole("ADMIN", "CUSTOMER", "USER")
                .antMatchers("/api/cart/**").hasRole("USER")
                .antMatchers("/api/order-items/**").hasAnyRole("ADMIN", "USER", "CUSTOMER")

                // 其他请求需要认证
                .anyRequest().authenticated();

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}