
package com.neerumarga.neerumarga_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class CedaConfig {

    @Value("${ceda.api.base-url}")
    private String baseUrl;

    @Value("${ceda.api.key}")
    private String apiKey;

    @Bean
    public RestClient cedaRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Accept", "application/json")
                .build();
    }
}
