package com.example.userapi.service;

import com.example.userapi.config.OpenAiProperties;
import com.example.userapi.domain.ChatMessage;
import com.example.userapi.dto.ChatResponse;
import com.example.userapi.dto.OpenAiChatPayload;
import com.example.userapi.exception.AiServiceException;
import com.example.userapi.repository.ChatMessageRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class OpenAiService {

    private final RestClient openAiRestClient;
    private final OpenAiProperties properties;
    private final ChatMessageRepository chatMessageRepository;

    public OpenAiService(
            RestClient openAiRestClient,
            OpenAiProperties properties,
            ChatMessageRepository chatMessageRepository
    ) {
        this.openAiRestClient = openAiRestClient;
        this.properties = properties;
        this.chatMessageRepository = chatMessageRepository;
    }

    @Transactional
    public ChatResponse chat(String prompt, String userEmail) {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new AiServiceException("OpenAI API key is not configured on the server");
        }

        String reply = callOpenAi(prompt);

        ChatMessage saved = chatMessageRepository.save(new ChatMessage(userEmail, prompt, reply));
        return new ChatResponse(saved.getId(), saved.getPrompt(), saved.getResponse(), saved.getCreatedDate());
    }

    @Transactional(readOnly = true)
    public List<ChatResponse> recentHistory() {
        return chatMessageRepository.findTop20ByOrderByCreatedDateDesc().stream()
                .map(m -> new ChatResponse(m.getId(), m.getPrompt(), m.getResponse(), m.getCreatedDate()))
                .toList();
    }

    private String callOpenAi(String prompt) {
        OpenAiChatPayload.Request request = new OpenAiChatPayload.Request(
                properties.getModel(),
                List.of(new OpenAiChatPayload.Message("user", prompt))
        );

        try {
            OpenAiChatPayload.Response response = openAiRestClient.post()
                    .uri("/chat/completions")
                    .body(request)
                    .retrieve()
                    .body(OpenAiChatPayload.Response.class);

            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new AiServiceException("OpenAI returned an empty response");
            }

            return response.choices().get(0).message().content();
        } catch (RestClientException ex) {
            throw new AiServiceException("Failed to call OpenAI: " + ex.getMessage(), ex);
        }
    }
}
