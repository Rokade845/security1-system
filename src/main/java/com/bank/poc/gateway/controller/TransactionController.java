package com.bank.poc.gateway.controller;

import com.bank.poc.gateway.dto.TransactionRequest;
import com.bank.poc.gateway.dto.TransactionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${system2.url}")
    private String system2Url;

    @PostMapping("/transaction")
    public ResponseEntity<TransactionResponse> handleTransaction(@RequestBody TransactionRequest request) {
        // Validate request
        if (request.getCardNumber() == null || request.getCardNumber().isEmpty()) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("Card number is required");
            return ResponseEntity.badRequest().body(error);
        }

        if (request.getPin() == null || request.getPin().isEmpty()) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("PIN is required");
            return ResponseEntity.badRequest().body(error);
        }

        if (request.getAmount() <= 0) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("Amount must be greater than 0");
            return ResponseEntity.badRequest().body(error);
        }

        if (!"withdraw".equals(request.getType()) && !"topup".equals(request.getType())) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("Transaction type must be 'withdraw' or 'topup'");
            return ResponseEntity.badRequest().body(error);
        }

        // Card range-based routing: only cards starting with '4' are accepted
        if (!request.getCardNumber().startsWith("4")) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("Card range not supported. Only cards starting with '4' are accepted.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        // Forward to System 2
        try {
            TransactionResponse response = restTemplate.postForObject(
                system2Url + "/process",
                request,
                TransactionResponse.class
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            TransactionResponse error = new TransactionResponse();
            error.setSuccess(false);
            error.setMessage("FAILED");
            error.setStatus("FAILED");
            error.setReason("System 2 unavailable: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
        }
    }
}

