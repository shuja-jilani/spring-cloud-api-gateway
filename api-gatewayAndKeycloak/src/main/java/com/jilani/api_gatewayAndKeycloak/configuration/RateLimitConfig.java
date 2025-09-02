package com.jilani.api_gatewayAndKeycloak.configuration;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig {

    @Bean
    public KeyResolver clientKeyResolver() {
        return exchange -> {
            String token = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    DecodedJWT jwt = JWT.decode(token);
                    String clientId = jwt.getClaim("azp").asString(); // Keycloak puts client_id in "azp"
                    if (clientId == null) {
                        clientId = jwt.getClaim("client_id").asString();
                    }
                    return Mono.justOrEmpty(clientId);  //if azp/clientid is null in the decoded token
                } catch (Exception e) {
                    return Mono.just("anonymous"); // fallback if token invalid
                }
            }
            return Mono.just("anonymous"); //client not found, all such reqeusts will be kept under anonymous together
        };
    }
}
