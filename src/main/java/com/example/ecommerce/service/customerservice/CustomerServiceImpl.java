package com.example.ecommerce.service.customerservice;

import com.example.ecommerce.dto.CustomerDto;
import com.example.ecommerce.dto.request.LoginRequest;
import com.example.ecommerce.dto.response.LoginResponse;
import com.example.ecommerce.dto.request.RefreshTokenRequest;
import com.example.ecommerce.exception.CustomerException;
import com.example.ecommerce.mapper.CustomerMapper;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.RefreshToken;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.security.JwtUtil;
import com.example.ecommerce.service.refreshtoken.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

//    without Lambok

//    private final AccountRepository accountRepository;
//
//    public AccountServiceImpl(AccountRepository accountRepository) {
//        this.accountRepository = accountRepository;
//    }

    @Override
    public CustomerDto createCustomer(CustomerDto customerDto) {
        if (customerRepository.existsByEmail(customerDto.getEmail())) {
            throw new CustomerException.CustomerAlreadyExistsException(
                    "Email " + customerDto.getEmail() + " is already taken");
        }

        Customer customer = CustomerMapper.toEntity(customerDto);
        customer.setPassword(passwordEncoder.encode(customerDto.getPassword()));

        Customer saved = customerRepository.save(customer);

        return CustomerMapper.toDto(saved);
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Customer customer = customerRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new CustomerException.CustomerNotFoundException(
                        "No account found with email " + loginRequest.getEmail()));

        if (!passwordEncoder.matches(loginRequest.getPassword(), customer.getPassword())) {
            throw new CustomerException.InvalidCustomerDataException("Invalid password");
        }

        String token = jwtUtil.generateToken(customer.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(customer.getEmail());

        return LoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken.getToken())
                .email(customer.getEmail())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .build();
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenRequest.getRefreshToken());
        Customer customer = refreshToken.getCustomer();

        String newAccessToken = jwtUtil.generateToken(customer.getEmail());

        return LoginResponse.builder()
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .email(customer.getEmail())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .build();
    }

    @Override
    public CustomerDto getProfile(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerException.CustomerNotFoundException(
                        "No account found with email " + email));
        return CustomerMapper.toDto(customer);
    }
}
