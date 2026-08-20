# BÀI 4: THIẾT KẾ SYSTEM PROMPT & XỬ LÝ ĐỐI THOẠI ĐIỀN KHUYẾT THÔNG TIN (SLOT FILLING)

Project độc lập thuộc chuỗi thực hành **Rikkei Intelligent Banking & Assistant Suite (RikkeiPay)** - Session 6.

## Project Structure
```
session 6/Bai4/
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
├── Bai4.md
├── README.md
└── src/
    ├── main/
    │   ├── java/com/rikkei/banking/
    │   │   ├── SlotFillingAgentApplication.java
    │   │   ├── DemonstrationSlotFillingRunner.java
    │   │   ├── config/
    │   │   │   └── BankingToolConfig.java
    │   │   ├── controller/
    │   │   │   └── BankingAgentController.java
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java
    │   │   │   ├── ChatRequest.java
    │   │   │   ├── TransactionStatus.java
    │   │   │   ├── TransferRequest.java
    │   │   │   └── TransferResponse.java
    │   │   └── service/
    │   │       └── CoreBankingService.java
    │   └── resources/
    │       └── application.properties
    └── test/java/com/rikkei/banking/
        └── SlotFillingAgentTest.java
```

## How to Run

1. **Chạy Integration Tests:**
   ```bash
   ./gradlew test
   ```

2. **Chạy Server Spring Boot:**
   ```bash
   ./gradlew bootRun
   ```

3. **Chạy mô phỏng đối thoại 2 lượt (Multi-turn Slot Filling):**
   - **Turn 1:**
     ```bash
     curl -X POST http://localhost:8080/api/v1/agent/chat \
       -H "Content-Type: application/json" \
       -d '{"prompt": "Chuyển giúp tôi 100k", "conversationId": "conv-101"}'
     ```
   - **Turn 2:**
     ```bash
     curl -X POST http://localhost:8080/api/v1/agent/chat \
       -H "Content-Type: application/json" \
       -d '{"prompt": "Tài khoản nhận là 123456789012 ngân hàng Techcombank nội dung mừng sinh nhật", "conversationId": "conv-101"}'
     ```
