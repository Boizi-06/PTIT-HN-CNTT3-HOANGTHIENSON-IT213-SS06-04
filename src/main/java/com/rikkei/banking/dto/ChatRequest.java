package com.rikkei.banking.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
    @NotBlank(message = "Câu lệnh người dùng (prompt) không được để trống")
    String prompt,

    String conversationId,

    String senderAccountId
) {
    public String getEffectiveConversationId() {
        return (conversationId != null && !conversationId.isBlank()) 
                ? conversationId : "session-user-default";
    }

    public String getEffectiveSenderAccountId() {
        return (senderAccountId != null && !senderAccountId.isBlank()) 
                ? senderAccountId : "ACC_USER_9999";
    }
}
