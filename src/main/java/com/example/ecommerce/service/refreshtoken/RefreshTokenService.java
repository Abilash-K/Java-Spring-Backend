package com.example.ecommerce.service.refreshtoken;

import com.example.ecommerce.model.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(String email);
    RefreshToken verifyRefreshToken(String token);
    void deleteByCustomerId(long customerId);
}
