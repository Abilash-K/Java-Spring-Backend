package com.example.ecommerce.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String refreshToken;
    private String email;
    private String firstName;
    private String lastName;
}
