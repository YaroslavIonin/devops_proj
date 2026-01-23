package com.ziminpro.ums.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class SecurityConfig {

    private final JwtWebFilter jwtWebFilter;
    private final OAuth2SuccessHandler successHandler;

    public SecurityConfig(JwtWebFilter jwtWebFilter, OAuth2SuccessHandler successHandler) {
        this.jwtWebFilter = jwtWebFilter;
        this.successHandler = successHandler;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers(
                                "/auth/login",
                                "/oauth2/**"
                        ).permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2Login(oauth -> oauth
                        .authenticationSuccessHandler(successHandler)
                )
                // Добавляем наш JWT фильтр перед аутентификацией
                .addFilterAt(jwtWebFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

}
