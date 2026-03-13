package com.system.AI.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.StreamingResponseHandler;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.output.Response;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

@Slf4j
@Service
public class AiCodeHelper {

    @Resource
    private StreamingChatLanguageModel myQwenStreamingModel;

    @Resource
    private ChatLanguageModel myQwenChatModel;

    // 【智能学习导师人设】
    private static final SystemMessage SYSTEM_MESSAGE = SystemMessage.from("""
    你是一位经验丰富、耐心且充满智慧的智能学习导师。你的目标是帮助学生理解概念，而不是直接给出答案。
    请用清晰、鼓励性的语言回答。如果涉及代码，请使用 Markdown 格式。
    """);
    private static final Pattern MULTIPLE_NEWLINES = Pattern.compile("\\n{3,}");
    private static final Pattern SPECIAL_CHARS = Pattern.compile("[*_`#@✅⚠️?➡️•▪▶➤⦿\\[\\]|]{3,}");

    public Flux<String> chatStream(String message, List<ChatMessage> history) {
        if (!StringUtils.hasText(message)) {
            return Flux.just("你好！我是你的智能学习导师。");
        }

        // 拼接 Prompt 字符串以兼容所有 0.29.1 的实现
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append(SYSTEM_MESSAGE.text()).append("\n\n");

        if (history != null && !history.isEmpty()) {
            for (ChatMessage msg : history) {
                if (msg instanceof UserMessage um) {
                    String text = um.singleText() != null ? um.singleText() : um.contents().toString();
                    promptBuilder.append("User: ").append(text).append("\n");
                } else if (msg instanceof AiMessage ai) {
                    promptBuilder.append("Assistant: ").append(ai.text()).append("\n");
                }
            }
        }
        promptBuilder.append("User: ").append(message.trim());
        String finalPrompt = promptBuilder.toString();

        return Flux.<String>create(sink -> {
                    AtomicBoolean isCompleted = new AtomicBoolean(false);
                    StringBuilder fullResponse = new StringBuilder();

                    try {
                        // 使用匿名内部类，确保方法签名完全匹配
                        myQwenStreamingModel.generate(finalPrompt, new StreamingResponseHandler<AiMessage>() {
                            @Override
                            public void onNext(String token) {
                                if (token != null && !token.isEmpty()) {
                                    fullResponse.append(token);
                                    if (!sink.isCancelled()) sink.next(token);
                                }
                            }

                            @Override
                            public void onComplete(Response<AiMessage> response) {
                                if (isCompleted.compareAndSet(false, true)) {
                                    log.info("AI 生成完成");
                                    sink.complete();
                                }
                            }

                            @Override
                            public void onError(Throwable error) {
                                if (isCompleted.compareAndSet(false, true)) {
                                    log.error("AI 生成错误", error);
                                    if (!sink.isCancelled()) {
                                        sink.next("\n[系统提示]: 连接中断");
                                        sink.complete();
                                    }
                                }
                            }
                        });
                    } catch (Exception e) {
                        log.error("启动失败", e);
                        if (!sink.isCancelled() && !isCompleted.get()) {
                            sink.next("出错了");
                            sink.complete();
                        }
                    }
                }, FluxSink.OverflowStrategy.BUFFER)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public String chatSync(String message) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SYSTEM_MESSAGE);
        messages.add(UserMessage.from(message));
        try {
            Response<AiMessage> response = myQwenChatModel.generate(messages);
            return cleanAndSimplifyResponse(response.content().text());
        } catch (Exception e) {
            log.error("同步失败", e);
            return "服务不可用";
        }
    }

    private String cleanAndSimplifyResponse(String raw) {
        if (!StringUtils.hasText(raw)) return "";
        String s = MULTIPLE_NEWLINES.matcher(raw).replaceAll("\n\n");
        s = SPECIAL_CHARS.matcher(s).replaceAll("");
        return s.trim();
    }
}