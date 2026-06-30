package com.example.userapi.controller;

import com.example.userapi.dto.ChatRequest;
import com.example.userapi.dto.ChatResponse;
import com.example.userapi.service.OpenAiService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/chats")
public class AiController {

    private final OpenAiService openAiService;

    public AiController(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> createChat(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal(expression = "username") String userEmail
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(openAiService.createChat(request.prompt(), userEmail));
    }

    @GetMapping
    public List<ChatResponse> listMyChats(
            @AuthenticationPrincipal(expression = "username") String userEmail
    ) {
        return openAiService.listMyChats(userEmail);
    }
}
