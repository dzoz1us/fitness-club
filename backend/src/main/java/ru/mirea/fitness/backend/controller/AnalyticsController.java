package ru.mirea.fitness.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.mirea.fitness.backend.dto.ApplicationAnalyticsResponse;
import ru.mirea.fitness.backend.dto.ClientAnalyticsResponse;
import ru.mirea.fitness.backend.service.ApplicationAnalyticsService;
import ru.mirea.fitness.backend.service.ClientAnalyticsService;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ClientAnalyticsService clientAnalyticsService;
    private final ApplicationAnalyticsService applicationAnalyticsService;

    public AnalyticsController(
            ClientAnalyticsService clientAnalyticsService,
            ApplicationAnalyticsService applicationAnalyticsService
    ) {
        this.clientAnalyticsService = clientAnalyticsService;
        this.applicationAnalyticsService = applicationAnalyticsService;
    }

    @GetMapping("/clients")
    public ClientAnalyticsResponse getClientAnalytics() {
        return clientAnalyticsService.getClientAnalytics();
    }

    @GetMapping("/applications")
    public ApplicationAnalyticsResponse getApplicationAnalytics() {
        return applicationAnalyticsService.getApplicationAnalytics();
    }
}