package com.recall.config;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpringAiConfigTest {
    @Test
    void removesWrappingQuotesFromGroqModelName() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class, RETURNS_SELF);
        ChatClient client = mock(ChatClient.class);
        when(builder.build()).thenReturn(client);

        assertThat(new SpringAiConfig().chatClient(builder, "\"openai/gpt-oss-120b\"")).isSameAs(client);

        ArgumentCaptor<ChatOptions> options = ArgumentCaptor.forClass(ChatOptions.class);
        verify(builder).defaultOptions(options.capture());
        assertThat(options.getValue()).isInstanceOf(OpenAiChatOptions.class);
        assertThat(((OpenAiChatOptions) options.getValue()).getModel()).isEqualTo("openai/gpt-oss-120b");
    }
}
