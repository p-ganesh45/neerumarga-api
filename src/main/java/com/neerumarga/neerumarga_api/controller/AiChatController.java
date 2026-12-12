
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.AiChatRequest;
import com.neerumarga.neerumarga_api.dto.AiChatResponse;
import com.neerumarga.neerumarga_api.service.AiChatService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    @ResponseStatus(HttpStatus.OK)
    public AiChatResponse chat(
            @Valid @RequestBody AiChatRequest request) {

        String answer = aiChatService.askQuestion(
                request.getQuestion()
        );

        return new AiChatResponse(answer);
    }
}
