package com.demo.avenidaveiculos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin("*") 
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario novoUsuario) {
        try {
            Usuario criado = authService.register(novoUsuario);
            criado.setSenha(null);
            return ResponseEntity.ok(criado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario credenciais) {
        try {
            Usuario usuario = authService.login(credenciais.getEmail(), credenciais.getSenha());
            usuario.setSenha(null);
            return ResponseEntity.ok(usuario); // devolve id, nome, email, perfil
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
