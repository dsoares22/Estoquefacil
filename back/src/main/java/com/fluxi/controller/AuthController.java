package com.fluxi.controller;

import com.fluxi.dto.LoginRequestDTO;
import com.fluxi.dto.LoginResponseDTO;
import com.fluxi.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO body) {
        return ResponseEntity.ok(authService.autenticar(body));
    }
}
