package com.system.controller;

import com.system.AI.ai.AiCodeHelper;
import com.system.dto.AI.ChatRequestDTO;
import com.system.entity.ResponseResult;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private AiCodeHelper aiCodeHelper;

    /**
     * 智能学习导师 - 流式输出 (SSE)
     * 不需要保存数据库，历史记录由前端维护并随请求发送
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody ChatRequestDTO request) {
        if (request == null || request.getMessage() == null) {
            return Flux.just("数据格式错误，请输入内容。");
        }

        // 将前端 DTO 转换为 LangChain4j 的 ChatMessage 对象
        List<ChatMessage> historyMessages = new ArrayList<>();
        if (request.getHistory() != null) {
            for (ChatRequestDTO.MessageDTO msg : request.getHistory()) {
                if ("user".equalsIgnoreCase(msg.getRole())) {
                    historyMessages.add(new UserMessage(msg.getContent()));
                } else if ("ai".equalsIgnoreCase(msg.getRole()) || "assistant".equalsIgnoreCase(msg.getRole())) {
                    historyMessages.add(new AiMessage(msg.getContent()));
                }
            }
        }

        log.info("接收到多轮对话请求，历史消息数: {}", historyMessages.size());

        // 调用 Service 处理
        return aiCodeHelper.chatStream(request.getMessage(), historyMessages);
    }

    /**
     * 简单测试接口 (单轮同步)
     */
    @GetMapping("/chat/test")
    public ResponseResult testChat(@RequestParam String msg) {
        String result = aiCodeHelper.chatSync(msg);
        return ResponseResult.okResult(result);
    }
}