package com.financeplatform.ingestionservice.repository;

import com.financeplatform.ingestionservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository = the layer that talks to the database.
 * This is only an interface: Spring Data generates the implementation at startup.
 * JpaRepository already gives us save(), findById(), findAll(), delete(), etc.
 * Method names like findByIdempotencyKey are turned into SQL automatically.
 */
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}
