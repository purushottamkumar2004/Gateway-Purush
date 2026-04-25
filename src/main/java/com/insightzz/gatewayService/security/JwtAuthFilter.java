package com.insightzz.gatewayService.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;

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
                System.out.println("JWT ERROR: " + e.getMessage());
                exchange.getResponse()
                        .setStatusCode(HttpStatus.UNAUTHORIZED);

                return exchange.getResponse().setComplete();
            }

//            return chain.filter(exchange);


        };
    }
}
