package com.insightzz.gatewayService.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Set;

@Slf4j
@Component
public class JwtAuthFilter extends AbstractGatewayFilterFactory<Object> {

    @Value("${jwt.secret}")
    private String secret;

    private Key key;

    @PostConstruct
    public void init() {
        key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    @Override
    public GatewayFilter apply(Object config) {

        return (exchange, chain) -> {
            System.out.println("JWT FILTER HIT");
            String path = exchange.getRequest().getURI().getPath();

            if (
                            path.matches("^/api/alerts/.*$")
                            || path.matches("^/whatsapp/.*$")
                            || path.matches("^/api/coalsampling/data-sync$")
                            || path.matches("^/api/coalsampling/[^/]+/uptime-sync$")
                            || path.matches("^/api/bowser/[^/]+/uptime-sync$")
                            || path.matches("^/api/alerts/internal/.*$")
                            || path.matches("^/api/bowser/data-sync$")
                            || path.matches("^/api/bowser/sync-feedback$")
                            || path.matches("^/api/conveyor/[^/]+/data-sync$")

                            || path.matches("^/api/conveyor/conveyor-syncTrueDefectRecords$")
                            || path.matches("^/api/conveyor/syncDefectCriteriaMaster$")

                            || path.matches("^/api/conveyor/markDefectCriteriaSynced$")

                            || path.matches("^/api/boulder/[^/]+/defect-criteria-sync$")
                            || path.matches("^/api/boulder/mark-synced/\\d+$")

                            || path.matches("^/api/conveyor/[^/]+/image-sync$")
                            || path.matches("^/api/conveyor/[^/]+/uptime-sync$")
                            || path.matches("^/api/conveyor/[^/]+/syncAlertDataConveyorOneTableHandler$")
                            || path.matches("^/api/dpc/[^/]+/syncAlertDataConveyorOneTableHandler$")
                            || path.matches("^/api/boulder/[^/]+/data-sync$")
                            || path.matches("^/api/boulder/[^/]+/image-sync$")
                            || path.matches("^/api/boulder/[^/]+/uptime-sync$")
                            || path.matches("^/api/wagon/[^/]+/.*sync.*$")
                            || path.matches("^/api/dpc/[^/]+/.*sync.*$")
                            || path.matches("^/api/limestone/[^/]+/.*sync.*$")
                            || path.matches("^/api/limestone/[^/]+/sync-uptime$")
            ) {
                return chain.filter(exchange);
            }
            String authHeader = exchange
                    .getRequest()
                    .getHeaders()
                    .getFirst("Authorization");
            System.out.println("HEADER: " + authHeader);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {

                exchange.getResponse()
                        .setStatusCode(HttpStatus.UNAUTHORIZED);

                return exchange.getResponse().setComplete();
            }

            String token = authHeader.substring(7);
            System.out.println("TOKEN RECEIVED: " + token);

            try {

//                Jwts.parserBuilder()
//                        .setSigningKey(key)
//                        .build()
//                        .parseClaimsJws(token);

                String username = Jwts.parserBuilder()
                        .setSigningKey(key)
                        .build()
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();
                System.out.println("JWT token: " + token);

                return chain.filter(
                        exchange.mutate()
                                .request(
                                        exchange.getRequest()
                                                .mutate()
                                                .headers(headers -> headers.add("X-User", username))
                                                .build()
                                )
                                .build()
                );

            } catch (Exception e) {
                log.error("JWT ERROR: " + e.getMessage());
                exchange.getResponse()
                        .setStatusCode(HttpStatus.UNAUTHORIZED);

                return exchange.getResponse().setComplete();
            }

//            return chain.filter(exchange);


        };
    }
}
