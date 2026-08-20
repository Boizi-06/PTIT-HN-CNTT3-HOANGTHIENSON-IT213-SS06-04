package com.rikkei.banking.dto;

public record TransferResponse(
    String transactionId,
    TransactionStatus status,
    String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.SUCCESS, message);
    }

    public static TransferResponse failed(String message) {
        return new TransferResponse(null, TransactionStatus.FAILED, message);
    }
}
