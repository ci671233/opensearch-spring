package com.example.opensearch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class OpenSearchConfig {

    @Value("${opensearch.host}")
    private String host;

    @Value("${opensearch.port}")
    private int port;

    @Value("${opensearch.username}")
    private String username;

    @Value("${opensearch.password}")
    private String password;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public String openSearchUrl() {
        return "http://" + host + ":" + port;
    }

    @Bean
    public String openSearchAuth() {
        return "Basic " + java.util.Base64.getEncoder()
            .encodeToString((username + ":" + password).getBytes());
    }
} 