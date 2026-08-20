package com.rikkei.banking;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import com.rikkei.banking.service.CoreBankingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DemonstrationSlotFillingRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemonstrationSlotFillingRunner.class);

    private final CoreBankingService coreBankingService;

    public DemonstrationSlotFillingRunner(CoreBankingService coreBankingService) {
        this.coreBankingService = coreBankingService;
    }

    @Override
    public void run(String... args) {
        log.info("==================================================================================");
        log.info("   RIKKEIPAY INTELLIGENT BANKING - BÀI 4: CHẠY MÔ PHỎNG ĐỐI THOẠI SLOT FILLING   ");
        log.info("==================================================================================\n");

        String conversationId = "conv-session-slot-filling-8888";

        // ----------------------------------------------------------------------------------
        // TURN 1: Người dùng đưa yêu cầu THIẾU THÔNG TIN (chỉ có số tiền 100k)
        // ----------------------------------------------------------------------------------
        log.info("----------------------------------------------------------------------------------");
        log.info("[TURN 1] PROMPT NGƯỜI DÙNG: \"Chuyển giúp tôi 100k\"");
        log.info("[AGENT PHÂN TÍCH SLOT FILLING]:");
        log.info("  + senderAccountId      : 'ACC_USER_9999' (Default Context)");
        log.info("  + amount               : 100,000.00 VND (Trích xuất thành công)");
        log.info("  + receiverAccountNumber: [THIẾU]");
        log.info("  + bankCode             : [THIẾU]");
        log.info("  + description          : [THIẾU]");
        log.info("--> KẾT LUẬN AGENT: THIẾU THÔNG TIN BẮT BUỘC -> TUYỆT ĐỐI KHÔNG GỌI TOOL!");

        log.info("\n[AGENT REPLIES TO USER (TURN 1)]:");
        log.info("""
            "Dạ, em nhận được yêu cầu chuyển số tiền 100,000 VND của anh/chị.
             Để hoàn tất lệnh chuyển tiền, anh/chị vui lòng cung cấp thêm:
             1. Số tài khoản người nhận
             2. Tên ngân hàng nhận (ví dụ: Vietcombank, Techcombank, MBBank...)
             3. Nội dung chuyển khoản (nếu có) ạ!"
            """);

        // ----------------------------------------------------------------------------------
        // TURN 2: Người dùng bổ sung thông tin còn thiếu
        // ----------------------------------------------------------------------------------
        log.info("----------------------------------------------------------------------------------");
        log.info("[TURN 2] PROMPT NGƯỜI DÙNG BỔ SUNG: \"Tài khoản nhận là 123456789012 ngân hàng Techcombank nội dung mừng sinh nhật\"");
        log.info("[CHAT MEMORY RECALL & SLOT FILLING UPDATE]:");
        log.info("  + senderAccountId      : 'ACC_USER_9999'");
        log.info("  + amount               : 100,000.00 VND (Từ Turn 1)");
        log.info("  + receiverAccountNumber: '123456789012' (Bổ sung từ Turn 2)");
        log.info("  + bankCode             : 'TCB' (Đã quy đổi từ Techcombank)");
        log.info("  + description          : 'mung sinh nhat' (Bổ sung từ Turn 2)");
        log.info("--> KẾT LUẬN AGENT: ĐÃ ĐỦ TẤT CẢ THÔNG TIN -> KÍCH HOẠT TOOL bankTransferTool!");

        // Thực thi Tool
        TransferRequest req = new TransferRequest(
            "ACC_USER_9999",
            "123456789012",
            "TCB",
            new BigDecimal("100000.00"),
            "mung sinh nhat"
        );

        TransferResponse response = coreBankingService.processTransfer(req);

        log.info("\n[AGENT REPLIES TO USER (TURN 2 - FINAL SUCCESS RESPONSE)]:");
        log.info("""
            {
              "success": true,
              "message": "Xử lý đối thoại thành công",
              "data": "Dạ, em đã thực hiện giao dịch chuyển khoản thành công cho anh/chị! Số tiền 100,000 VND đã được chuyển tới tài khoản 123456789012 (Techcombank - TCB) với nội dung 'mung sinh nhat'. Mã giao dịch: %s. Số dư còn lại: 4,900,000 VND.",
              "timestamp": "2026-08-20T08:28:40"
            }
            """, response.transactionId());

        log.info("==================================================================================");
        log.info("      HOÀN THÀNH DEMO ĐỐI THOẠI ĐIỀN KHUYẾT THÔNG TIN (SLOT FILLING & CHAT MEMORY) ");
        log.info("==================================================================================");
    }
}
