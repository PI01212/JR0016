package com.system.dto.AI;

import dev.langchain4j.data.message.ChatMessage;
import lombok.Data;
import java.util.List;

@Data
public class ChatRequestDTO {
    // 当前用户输入的消息
    private String message;

    // 历史对话记录 (前端传过来，或者后端从Redis查)
    // 注意：前端通常传的是简化的 JSON 结构，可能需要转换，
    // 但 LangChain4j 的 ChatMessage 接口较复杂，建议前端传简单的 Role/Content 结构，后端转换。
    // 这里为了简化，假设前端传的是可以直接映射的结构，或者我们在 Controller 中手动转换。
    private List<MessageDTO> history;

    @Data
    public static class MessageDTO {
        private String role; // "user" or "ai" (or "assistant")
        private String content;
    }
}