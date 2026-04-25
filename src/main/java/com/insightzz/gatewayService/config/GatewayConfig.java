package com.insightzz.gatewayService.config;

import com.insightzz.gatewayService.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtAuthFilter jwtFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()

                .route("boulder-service",
                        r -> r.path("/api/report/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8081"))

                .build();
    }
}
