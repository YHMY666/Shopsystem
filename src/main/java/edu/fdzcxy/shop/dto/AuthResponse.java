package edu.fdzcxy.shop.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthResponse {
    // getters and setters
    private boolean success;
    private String message;
    private String token;
    private Object data;

    public AuthResponse(boolean success, String message, String token, Object data) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.data = data;
    }

}