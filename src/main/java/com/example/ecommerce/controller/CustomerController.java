package com.example.ecommerce.controller;


import com.example.ecommerce.dto.response.ApiResponse;
import com.example.ecommerce.dto.CustomerDto;
import com.example.ecommerce.dto.request.LoginRequest;
import com.example.ecommerce.dto.response.LoginResponse;
import com.example.ecommerce.dto.request.RefreshTokenRequest;
import com.example.ecommerce.service.customerservice.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CustomerDto>> createCustomer(@Valid @RequestBody CustomerDto customerDto) {
        CustomerDto responseDto = customerService.createCustomer(customerDto);
        ApiResponse<CustomerDto> response = ApiResponse.<CustomerDto>builder()
                .success(true)
                .message("Customer created successfully")
                .data(responseDto)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = customerService.login(loginRequest);
        ApiResponse<LoginResponse> response = ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Login successful")
                .data(loginResponse)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        LoginResponse loginResponse = customerService.refreshToken(refreshTokenRequest);
        ApiResponse<LoginResponse> response = ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Token refreshed successfully")
                .data(loginResponse)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerDto>> getProfile(Authentication authentication) {
        String email = authentication.getName();
        CustomerDto customerDto = customerService.getProfile(email);
        ApiResponse<CustomerDto> response = ApiResponse.<CustomerDto>builder()
                .success(true)
                .message("Profile fetched successfully")
                .data(customerDto)
                .build();
        return ResponseEntity.ok(response);
    }
}
