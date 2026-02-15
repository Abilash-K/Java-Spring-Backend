package com.example.ecommerce.repository;

import com.example.ecommerce.model.Customer;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(@NotBlank String email);
    Optional<Customer> findByEmail(String email);
}
