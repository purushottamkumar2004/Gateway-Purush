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
                        r -> r.path("/api/boulder/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8083"))

                .route("wagon-service",
                        r -> r.path("/api/wagon/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8084"))

                .route("dpc-service",
                        r -> r.path("/api/dpc/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8085"))

                .route("conveyor-service",
                        r -> r.path("/api/conveyor/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8086"))

                .route("limestone-service",
                        r -> r.path("/api/limestone/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8089"))

                .route("bowser-service",
                        r -> r.path("/api/bowser/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8090"))

                .route("adoption-service",
                        r -> r.path("/api/adoption/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8091"))

                .route("alert-service",
                        r -> r.path("/api/alerts/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8092"))

                // Meta WhatsApp webhook -> new alertService (8097). Public: Meta sends no JWT; the alertService
                // checks Meta's X-Hub-Signature-256 itself. Body and headers are passed through unchanged.
                .route("whatsapp-webhook",
                        r -> r.path("/whatsapp/**")
                                .uri("http://localhost:8097"))

                .route("coal-sampling-service",
                        r -> r.path("/api/coalsampling/**")
                                .filters(f ->
                                        f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8093"))

                // Public: login and refresh, no JWT filter, defined FIRST
                .route("dcc-auth-service",
                        r -> r.path("/api/dcc/auth/**")
                                .uri("http://localhost:8096"))

// Protected: everything else under /api/dcc
                .route("dcc-service",
                        r -> r.path("/api/dcc/**")
                                .filters(f -> f.filter(jwtFilter.apply(new Object())))
                                .uri("http://localhost:8096"))
                .build();
    }
}
