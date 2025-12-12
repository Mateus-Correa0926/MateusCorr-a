package com.demo.avenidaveiculos.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.demo.avenidaveiculos.entity.Perfil;
import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public Usuario register(Usuario usuario) {
        // verifica se email já existe
        Optional<Usuario> existente = usuarioRepository.findByEmail(usuario.getEmail());
        if (existente.isPresent()) {
            throw new RuntimeException("E-mail já cadastrado");
        }

        // primeiro usuário cadastrado vira admin, os outros funcionários
        if (usuario.getPerfil() == null) {
            boolean existeAdmin = usuarioRepository.existsByPerfil(Perfil.ADMIN);
            usuario.setPerfil(existeAdmin ? Perfil.FUNCIONARIO : Perfil.ADMIN);
        }

        return usuarioRepository.save(usuario);
    }

    public Usuario login(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!usuario.getSenha().equals(senha)) {
            throw new RuntimeException("Senha inválida");
        }

        return usuario;
    }
}
