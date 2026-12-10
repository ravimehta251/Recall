package com.recall.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ChatServiceTest {
    @Test
    void answersWithoutCallingAiWhenNoCitedContextWasFound() {
        ChatClient chatClient = mock(ChatClient.class);
        ChatMessageWriter writer = mock(ChatMessageWriter.class);
        ChatSession session = new ChatSession();
        ChatService service = new ChatService(null, null, writer, null, null,
                null, chatClient, new ObjectMapper());

        var events = service.stream(new ChatService.StreamContext(session, "question", List.of()))
                .collectList().block();

        assertThat(events).extracting(event -> event.event())
                .containsExactly("token", "citations", "done");
        assertThat(events.getFirst().data()).contains("couldn't find relevant information");
        verify(writer).saveAssistant(session,
                "I couldn't find relevant information in the documents in this space. " +
                        "Upload a document or ask about one that has finished processing.", "[]");
        verifyNoInteractions(chatClient);
    }
}
