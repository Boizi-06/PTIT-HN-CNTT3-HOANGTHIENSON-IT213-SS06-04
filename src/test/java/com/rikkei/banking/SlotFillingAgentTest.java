package com.rikkei.banking;

import com.rikkei.banking.dto.TransactionStatus;
import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import com.rikkei.banking.service.CoreBankingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SlotFillingAgentTest {

    @Autowired
    private CoreBankingService coreBankingService;

    @Autowired
    private Function<TransferRequest, TransferResponse> bankTransferTool;

    @Test
    @DisplayName("TC01: Đảm bảo khi đủ thông tin Slot Filling -> Tool bankTransferTool chạy thành công")
    void testCompleteSlotFillingExecution() {
        TransferRequest completeRequest = new TransferRequest(
            "ACC_USER_9999",
            "123456789012",
            "TCB",
            new BigDecimal("100000.00"),
            "mung sinh nhat"
        );

        TransferResponse response = bankTransferTool.apply(completeRequest);

        assertNotNull(response);
        assertEquals(TransactionStatus.SUCCESS, response.status());
        assertNotNull(response.transactionId());
        assertTrue(response.message().contains("Chuyển khoản thành công"));
    }
}
