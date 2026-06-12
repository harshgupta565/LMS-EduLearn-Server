package com.edulearn.assessment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class CourseServiceConfig {

    @Value("${course.service.url}")
    private String courseServiceUrl;

    @Bean
    public WebClient courseWebClient() {
        return WebClient.builder()
                .baseUrl(courseServiceUrl)
                .build();
    }
}