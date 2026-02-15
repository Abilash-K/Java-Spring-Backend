package com.example.ecommerce.service.refreshtoken;

import com.example.ecommerce.exception.CustomerException;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.RefreshToken;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final CustomerRepository customerRepository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerException.CustomerNotFoundException(
                        "No account found with email " + email));

        // Delete any existing refresh tokens for this customer
        refreshTokenRepository.deleteByCustomerId(customer.getId());

        RefreshToken refreshToken = RefreshToken.builder()
                .customer(customer)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new CustomerException.InvalidCustomerDataException(
                        "Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new CustomerException.InvalidCustomerDataException(
                    "Refresh token has expired. Please login again.");
        }

        return refreshToken;
    }

    @Override
    @Transactional
    public void deleteByCustomerId(long customerId) {
        refreshTokenRepository.deleteByCustomerId(customerId);
    }
}
