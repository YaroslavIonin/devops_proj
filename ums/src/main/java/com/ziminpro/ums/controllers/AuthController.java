package com.ziminpro.ums.controllers;

import com.ziminpro.ums.dtos.LoginRequest;
import com.ziminpro.ums.dtos.Roles;
import com.ziminpro.ums.dtos.User;
import com.ziminpro.ums.security.JwtService;
import com.ziminpro.ums.dao.UmsRepository;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UmsRepository repository;
    private final JwtService jwtService;

    public AuthController(UmsRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<?>> login(@RequestBody Mono<LoginRequest> loginRequestMono) {
        return loginRequestMono.flatMap(req -> {
            User user = repository.findUserByEmail(req.getEmail());
            if (user == null || !user.getPassword().equals(req.getPassword())) {
                return Mono.just(ResponseEntity.status(401).body("Invalid credentials"));
            }

            String token = jwtService.generateToken(user);
            return Mono.just(ResponseEntity.ok(Map.of("accessToken", token)));
        });
    }
}
