package com.rikkei.banking.service;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CoreBankingService {

    private static final Logger log = LoggerFactory.getLogger(CoreBankingService.class);

    private final Validator validator;
    private final Map<String, BigDecimal> accountBalances = new ConcurrentHashMap<>();

    public CoreBankingService(Validator validator) {
        this.validator = validator;
        accountBalances.put("ACC_USER_9999", new BigDecimal("5000000.00")); // Số dư 5M
    }

    public TransferResponse processTransfer(TransferRequest request) {
        log.info("================================================================================");
        log.info("[SLOT FILLING COMPLETED -> TOOL EXECUTED] CoreBankingService.processTransfer(...)");
        log.info("  + Sender Account  : {}", request.senderAccountId());
        log.info("  + Receiver Account: {}", request.receiverAccountNumber());
        log.info("  + Bank Code       : {}", request.bankCode());
        log.info("  + Amount          : {} VND", request.amount());
        log.info("  + Description     : '{}'", request.description());
        log.info("================================================================================");

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            StringBuilder errorMsg = new StringBuilder("Dữ liệu đầu vào không hợp lệ: ");
            for (ConstraintViolation<TransferRequest> v : violations) {
                errorMsg.append("[").append(v.getPropertyPath()).append(": ").append(v.getMessage()).append("] ");
            }
            log.error("[SLOT FILLING ERROR] Vi phạm Validation: {}", errorMsg);
            return TransferResponse.failed(errorMsg.toString());
        }

        String senderId = request.senderAccountId();
        BigDecimal currentBalance = accountBalances.getOrDefault(senderId, new BigDecimal("5000000.00"));

        if (currentBalance.compareTo(request.amount()) < 0) {
            String failMsg = String.format("Giao dịch THẤT BẠI: Tài khoản [%s] không đủ số dư. (Số dư: %s VND, Yêu cầu: %s VND)",
                    senderId, currentBalance, request.amount());
            log.warn("[SLOT FILLING FAIL] {}", failMsg);
            return TransferResponse.failed(failMsg);
        }

        BigDecimal newBalance = currentBalance.subtract(request.amount());
        accountBalances.put(senderId, newBalance);

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String successMsg = String.format("Chuyển khoản thành công %s VND tới tài khoản %s (%s). Nội dung: '%s'. Mã giao dịch: %s. Số dư còn lại: %s VND.",
                request.amount(), request.receiverAccountNumber(), request.bankCode(), request.description(), transactionId, newBalance);

        log.info("[SLOT FILLING SUCCESS] {}", successMsg);
        return TransferResponse.success(transactionId, successMsg);
    }
}
