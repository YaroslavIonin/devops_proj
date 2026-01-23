package com.ziminpro.ums.security;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.ziminpro.ums.dao.UmsRepository;
import com.ziminpro.ums.dtos.Roles;
import com.ziminpro.ums.dtos.User;

import reactor.core.publisher.Mono;

@Component
public class OAuth2SuccessHandler implements ServerAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UmsRepository umsRepository;

    public OAuth2SuccessHandler(JwtService jwtService, UmsRepository umsRepository) {
        this.jwtService = jwtService;
        this.umsRepository = umsRepository;
    }

    @Override
    public Mono<Void> onAuthenticationSuccess(
            WebFilterExchange webFilterExchange,
            Authentication authentication) {

        ServerWebExchange exchange = webFilterExchange.getExchange();

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        String email = token.getPrincipal().getAttribute("email");
        if (email == null) {
            String login = token.getPrincipal().getAttribute("login");
            email = login + "@github.local";
        }

        String name = token.getPrincipal().getAttribute("name");
        if (name == null) {
            name = token.getPrincipal().getAttribute("login");
        }

        User user = umsRepository.findUserByEmail(email);
        if (user == null) {
            user = new User();
            user.setId(UUID.randomUUID());
            user.setEmail(email);
            user.setName(name);
//            Roles defaultRole = new Roles(UUID.randomUUID(), "USER", "Standard user");
//            user.addRole(defaultRole);

            umsRepository.createUser(user);
        }

        String jwt = jwtService.generateToken(user);

        byte[] body = ("{\"accessToken\":\"" + jwt + "\"}")
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponse().setStatusCode(HttpStatus.OK);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");

        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(body))
        );
    }
}
