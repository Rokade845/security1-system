package com.bank.poc.gateway.dto;

import lombok.Data;

@Data
public class TransactionResponse {
    private boolean success;
    private String message;
    private String status;
    private String reason;
    private Double balance;
    private Long transactionId;
}

