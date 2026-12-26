package com.inventory.agent.inventory;

import com.inventory.agent.runtime.AgentException;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class LlmClient {
    private final String baseUrl;
    private final String apiKey;
    private final String modelName;
    private final int timeoutSeconds;
    private volatile ChatLanguageModel model;

    public LlmClient(@Value("${llm.base-url}") String baseUrl,
                     @Value("${llm.api-key:}") String apiKey,
                     @Value("${llm.model}") String modelName,
                     @Value("${llm.timeout-seconds:90}") int timeoutSeconds) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.timeoutSeconds = timeoutSeconds;
    }

    public boolean available() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String complete(String system, String user) {
        if (!available()) {
            throw new AgentException("LLM_UNAVAILABLE", "未配置 LLM_API_KEY");
        }
        Response<AiMessage> response = model().generate(
                SystemMessage.from(system),
                UserMessage.from(user)
        );
        return response.content().text();
    }

    private ChatLanguageModel model() {
        if (model == null) {
            synchronized (this) {
                if (model == null) {
                    model = OpenAiChatModel.builder()
                            .baseUrl(baseUrl)
                            .apiKey(apiKey)
                            .modelName(modelName)
                            .timeout(Duration.ofSeconds(timeoutSeconds))
                            .build();
                }
            }
        }
        return model;
    }
}
