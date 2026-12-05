package com.financeplatform.ingestionservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financeplatform.ingestionservice.dto.CreateTransactionRequest;
import com.financeplatform.ingestionservice.dto.TransactionResponse;
import com.financeplatform.ingestionservice.service.TransactionService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Controller = the HTTP layer. It only deals with HTTP concerns:
 * reading the request, triggering validation, choosing the status code.
 * Business rules live in the service.
 */
@RestController
@RequestMapping("/transactions")
public class TransactionController {

  private final TransactionService service;

  public TransactionController(TransactionService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<TransactionResponse> create(
      @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
      @Valid @RequestBody CreateTransactionRequest request) {

    TransactionService.CreationResult result = service.create(idempotencyKey, request);

    // 201 Created for a new transaction, 200 OK when it is a repeat of an earlier
    // request
    HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
    return ResponseEntity.status(status).body(result.transaction());
  }
}
