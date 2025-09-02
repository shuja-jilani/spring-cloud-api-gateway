package com.jilani.api_gatewayAndKeycloak.configuration;

import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;

@Component
public class UserHeaderRelayFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Principal is available only AFTER the JWT has been validated by the resource server
        return exchange.getPrincipal()
                .cast(AbstractAuthenticationToken.class)
                .flatMap(auth -> {
                    Object principal = auth.getPrincipal();
                    if (principal instanceof Jwt jwt) {
                        String sub = jwt.getSubject(); // standard OIDC subject
                        String username = jwt.getClaimAsString("preferred_username"); // Keycloak’s user name claim

                        var mutatedRequest = exchange.getRequest().mutate()
                                .headers(h -> {
                                    h.set("X-User-Id", sub);
                                    if (username != null) h.set("X-User-Name", username);
                                })
                                .build();

                        return chain.filter(exchange.mutate().request(mutatedRequest).build());
                    }
                    // If not a JWT (shouldn’t happen for protected routes), just continue
                    return chain.filter(exchange);
                })
                // If there was no principal at all (e.g., actuator), just continue
                .switchIfEmpty(chain.filter(exchange));
    }

    // Run early, before most filters
    @Override public int getOrder() { return -1; }
}
