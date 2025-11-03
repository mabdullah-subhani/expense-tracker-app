package com.demoproject.gatewayservice.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // Expenses route

                .route("expense-service", r -> r.path("/api/expenses/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("expenseServiceCircuitBreaker")
                                .setFallbackUri("forward:/fallback/expenses")))
                        .uri("http://localhost:8081"))

                //  Categories route

                .route("category-service", r -> r.path("/api/categories/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("categoryServiceCircuitBreaker")
                                .setFallbackUri("forward:/fallback/categories")))
                        .uri("http://localhost:8081"))

                // Route for auth-service

                .route("auth-service", r -> r.path("/auth/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("authServiceCircuitBreaker")
                                .setFallbackUri("forward:/fallback/auth")))
                        .uri("lb://AUTH-SERVICE"))
                .build();
    }
}


