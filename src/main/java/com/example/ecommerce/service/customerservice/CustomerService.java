package com.example.ecommerce.service.customerservice;

import com.example.ecommerce.dto.CustomerDto;
import com.example.ecommerce.dto.request.LoginRequest;
import com.example.ecommerce.dto.response.LoginResponse;
import com.example.ecommerce.dto.request.RefreshTokenRequest;

public interface CustomerService {
    CustomerDto createCustomer(CustomerDto customerDto);
    LoginResponse login(LoginRequest loginRequest);
    LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
    CustomerDto getProfile(String email);
}
