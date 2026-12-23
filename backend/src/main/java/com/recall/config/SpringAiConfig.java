package com.recall.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAiConfig {
    @Bean
    ChatClient chatClient(ChatClient.Builder builder,
                          @Value("${GROQ_CHAT_MODEL:llama-3.3-70b-versatile}") String model) {
        String normalizedModel = model.trim();
        if (normalizedModel.length() >= 2 &&
                ((normalizedModel.startsWith("\"") && normalizedModel.endsWith("\"")) ||
                 (normalizedModel.startsWith("'") && normalizedModel.endsWith("'")))) {
            normalizedModel = normalizedModel.substring(1, normalizedModel.length() - 1);
        }
        return builder.defaultOptions(OpenAiChatOptions.builder().model(normalizedModel).build()).build();
    }
}
