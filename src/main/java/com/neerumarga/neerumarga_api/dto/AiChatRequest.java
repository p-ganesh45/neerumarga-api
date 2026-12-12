
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.NotBlank;

public class AiChatRequest {

    @NotBlank(message = "Question cannot be empty")
    private String question;

    public AiChatRequest() {
    }

    public AiChatRequest(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
