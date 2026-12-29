package com.eventhub.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/health"
    );

    private final SecretKey key;

    public JwtAuthGlobalFilter(
            @Value("${app.jwt.secret:eventhub-super-secret-jwt-key-2026-minimum-32-bytes}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // Allow CORS preflight and public endpoints (auth + browsing events/categories)
        if (HttpMethod.OPTIONS.equals(method)
                || PUBLIC_PATHS.stream().anyMatch(path::startsWith)
                || (HttpMethod.GET.equals(method) && (path.startsWith("/api/events") || path.startsWith("/api/categories")))) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(authHeader.substring(7))
                    .getPayload();

            String role = String.valueOf(claims.get("role"));
            boolean isOrganizerOrAdmin = "ORGANIZER".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);

            // Role-based access control for organizer/admin endpoints
            boolean restricted =
                    ((HttpMethod.POST.equals(method) || HttpMethod.PUT.equals(method) || HttpMethod.DELETE.equals(method))
                            && (path.startsWith("/api/categories") || (path.startsWith("/api/events") && !path.contains("/reserve"))))
                    || (HttpMethod.POST.equals(method) && path.startsWith("/api/checkins"))
                    || path.startsWith("/api/reports");

            if (restricted && !isOrganizerOrAdmin) {
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            ServerHttpRequest mutated = request.mutate()
                    .header("X-User-Name", claims.getSubject())
                    .header("X-User-Role", role)
                    .header("X-User-Id", String.valueOf(claims.get("userId")))
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception ex) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
