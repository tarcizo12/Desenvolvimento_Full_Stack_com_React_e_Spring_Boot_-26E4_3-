package com.auth.controller;

import com.auth.dto.LoginRequest;
import com.auth.dto.LoginResponse;
import com.auth.service.AuthService;
import com.auth.service.JwtService;
import com.auth.service.TokenRevocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final TokenRevocationService revocationService;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            TokenRevocationService revocationService) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.revocationService = revocationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse(null);
        return ResponseEntity.ok(new LoginResponse(
                null,
                "Bearer",
                0,
                authentication.getName(),
                role
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            if (jwtService.tokenValido(token)) {
                String jti = jwtService.extrairClaims(token).getId();
                revocationService.revoke(jti);
            }
        }
        return ResponseEntity.noContent().build();
    }
}
