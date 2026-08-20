package com.rikkei.banking.config;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import com.rikkei.banking.service.CoreBankingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class BankingToolConfig {

    @Bean
    @Description(
        "Thực hiện giao dịch chuyển khoản ngân hàng qua hệ thống Napas. " +
        "CHỈ ĐƯỢC PHÉP GỌI khi đã thu thập ĐẦY ĐỦ các thông tin: " +
        "senderAccountId (ID tài khoản nguồn), " +
        "receiverAccountNumber (Số tài khoản nhận), " +
        "bankCode (Mã ngân hàng nhận: VCB, TCB, MB, BIDV, CTG, ACB...), " +
        "amount (Số tiền VND, tối thiểu 10,000 VND), " +
        "description (Nội dung chuyển khoản)."
    )
    public Function<TransferRequest, TransferResponse> bankTransferTool(CoreBankingService coreBankingService) {
        return coreBankingService::processTransfer;
    }
}
