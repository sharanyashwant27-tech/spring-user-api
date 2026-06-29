package com.example.userapi.controller;

import com.example.userapi.dto.ChatRequest;
import com.example.userapi.dto.ChatResponse;
import com.example.userapi.service.OpenAiService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final OpenAiService openAiService;

    public AiController(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            Principal principal
    ) {
        String userEmail = principal != null ? principal.getName() : null;
        return ResponseEntity.ok(openAiService.chat(request.prompt(), userEmail));
    }

    @GetMapping("/history")
    public List<ChatResponse> history() {
        return openAiService.recentHistory();
    }
}
