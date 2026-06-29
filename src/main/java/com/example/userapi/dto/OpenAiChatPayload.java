package com.example.userapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Internal records mapping the OpenAI Chat Completions request/response shape.
 * These never reach the browser; the React client only sees {@link ChatResponse}.
 */
public final class OpenAiChatPayload {

    private OpenAiChatPayload() {
    }

    public record Message(String role, String content) {
    }

    public record Request(String model, List<Message> messages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<Choice> choices) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Choice(Message message) {
        }
    }
}
