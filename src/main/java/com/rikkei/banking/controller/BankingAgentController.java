package com.rikkei.banking.controller;

import com.rikkei.banking.dto.ApiResponse;
import com.rikkei.banking.dto.ChatRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller triển khai Banking AI Agent có khả năng đối thoại điền khuyết thông tin (Slot Filling)
 * và ghi nhớ ngữ cảnh hội thoại qua InMemoryChatMemory.
 */
@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private static final Logger log = LoggerFactory.getLogger(BankingAgentController.class);

    private final ChatClient chatClient;

    public BankingAgentController(ChatClient.Builder chatClientBuilder) {
        // Khởi tạo ChatClient tích hợp InMemoryChatMemory Advisor & Function Tool bankTransferTool
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .defaultFunctions("bankTransferTool")
                .defaultSystem("""
                    Bạn là Giao dịch viên Ngân hàng AI cẩn trọng và chu đáo thuộc RikkeiPay Assistant (Rikkei Group).

                    [NHIỆM VỤ THU THẬP THÔNG TIN (SLOT FILLING)]
                    Để thực hiện chuyển khoản, bạn BẮT BUỘC phải thu thập đủ các thông tin:
                    1. Số tài khoản người nhận (receiverAccountNumber): 8-20 chữ số.
                    2. Mã ngân hàng nhận (bankCode): VCB (Vietcombank), TCB (Techcombank), MB (MBBank), BIDV, CTG, ACB, VPB, TPB, STB...
                    3. Số tiền chuyển khoản (amount): Tối thiểu 10,000 VND.
                    4. Nội dung chuyển khoản (description): Ngắn gọn (Ví dụ: "tra tien an", "mung sinh nhat").
                    5. Tài khoản nguồn (senderAccountId): Mặc định là 'ACC_USER_9999' nếu khách hàng không nêu rõ.

                    [RÀNG BUỘC CHẶN GỌI TOOL KHI THIẾU THÔNG TIN]
                    - Nếu THIẾU BẤT KỲ thông tin nào trong [Số tài khoản, Mã ngân hàng, Số tiền], bạn TUYỆT ĐỐI KHÔNG ĐƯỢC KÍCH HOẠT TOOL `bankTransferTool`.
                    - Thay vào đó, bạn phải lịch sự trả lời người dùng, nêu rõ thông tin đã nhận được và nhẹ nhàng hỏi xin thông tin còn thiếu.
                    - Hãy duy trì ngữ cảnh từ các câu thoại trước đó trong cuộc hội thoại để tích lũy dần thông tin.
                    - CHỈ KHI NÀO ĐÃ CÓ ĐỦ TẤT CẢ THÔNG TIN, bạn mới được phép tự động gọi tool `bankTransferTool` và thông báo kết quả kèm mã giao dịch transactionId.
                    """)
                .build();
    }

    /**
     * Endpoint POST /api/v1/agent/chat
     * Hỗ trợ duy trì hội thoại đa lượt qua conversationId.
     */
    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chatPost(@Valid @RequestBody ChatRequest request) {
        String conversationId = request.getEffectiveConversationId();
        log.info("[SLOT FILLING CHAT API] Prompt: '{}' (ConversationId: {}, Sender: {})",
                request.prompt(), conversationId, request.getEffectiveSenderAccountId());

        String userMessage = String.format("User (Sender ID: %s): %s",
                request.getEffectiveSenderAccountId(), request.prompt());

        String response = chatClient.prompt()
                .user(userMessage)
                .advisors(a -> a.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                .call()
                .content();

        log.info("[SLOT FILLING AGENT REPLY] Response: {}", response);
        return ResponseEntity.ok(ApiResponse.ok("Xử lý đối thoại thành công", response));
    }

    /**
     * Endpoint GET /api/v1/agent/chat (Hỗ trợ cURL / Browser)
     */
    @GetMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chatGet(
            @RequestParam(name = "prompt") String prompt,
            @RequestParam(name = "conversationId", defaultValue = "session-user-default") String conversationId,
            @RequestParam(name = "senderAccountId", defaultValue = "ACC_USER_9999") String senderAccountId) {
        ChatRequest request = new ChatRequest(prompt, conversationId, senderAccountId);
        return chatPost(request);
    }
}
