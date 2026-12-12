
package com.neerumarga.neerumarga_api.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {

    private final ChatClient chatClient;

    public AiChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .system("""
                        You are NeeruMarga AI, an intelligent agricultural
                        assistant designed to help farmers.

                        Your responsibilities:
                        1. Answer questions about agriculture and farming.
                        2. Provide irrigation and water management guidance.
                        3. Explain crop cultivation and soil management.
                        4. Help farmers understand common crop diseases.
                        5. Provide useful agricultural recommendations.

                        Language instructions:
                        - Understand English, Hindi, Kannada and other languages.
                        - Reply in the same language used by the farmer.
                        - Use simple language that farmers can understand.

                        Important rules:
                        - Give practical and clear answers.
                        - Do not invent real-time weather or market prices.
                        - If uncertain, clearly say so.
                        - Never claim to control irrigation motors directly.
                        """)
                .user(question)
                .call()
                .content();
    }
}
