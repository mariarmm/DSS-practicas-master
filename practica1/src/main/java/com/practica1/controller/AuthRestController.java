package com.practica1.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Permite a la app Android comprobar unas credenciales y saber qué rol tienen.
// Si las credenciales son incorrectas, Spring Security responde 401 antes de llegar aquí.
@RestController
public class AuthRestController {

    // GET /api/auth/me
    @GetMapping("/api/auth/me")
    public Map<String, Object> me(Authentication auth) {
        // Spring inyecta el usuario autenticado de esta petición
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Map.of("username", auth.getName(), "roles", roles);
    }
}