
package com.neerumarga.neerumarga_api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neerumarga.neerumarga_api.dto.CropDiseaseResponse;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CropDiseaseService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CropDiseaseService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public CropDiseaseResponse detectDisease(
            String cropName,
            MultipartFile image) {

        try {
            System.out.println("Crop disease detection started");

            String prompt = """
                    You are NeeruMarga AI, an agricultural assistant.

                    Analyze this crop photograph.

                    Crop name: %s

                    Identify possible diseases from visible symptoms.

                    Return ONLY valid JSON:
                    {
                      "diseaseName": "Disease name",
                      "confidence": "Low, Medium, or High",
                      "symptoms": "Visible symptoms",
                      "treatment": "Suggested treatment",
                      "prevention": "Preventive measures"
                    }

                    If identification is uncertain, clearly say so.
                    Do not invent diagnoses or recommend unsafe pesticides.
                    """.formatted(cropName);

            ByteArrayResource imageResource =
                    new ByteArrayResource(image.getBytes()) {
                        @Override
                        public String getFilename() {
                            return "crop-image";
                        }
                    };

            System.out.println("Sending image to Gemini...");

            String response = chatClient.prompt()
                    .user(user -> user
                            .text(prompt)
                            .media(
                                    MimeTypeUtils.parseMimeType(
                                            image.getContentType()),
                                    imageResource))
                    .call()
                    .content();

            System.out.println("Gemini response received!");

            CropDiseaseResponse result = objectMapper.readValue(
                    response,
                    CropDiseaseResponse.class);

            System.out.println("Disease analysis completed!");

            return result;

        } catch (Exception exception) {

            System.err.println("Crop disease detection failed!");
            exception.printStackTrace();

            throw new RuntimeException(
                    "Failed to analyze crop image",
                    exception);
        }
    }
}
