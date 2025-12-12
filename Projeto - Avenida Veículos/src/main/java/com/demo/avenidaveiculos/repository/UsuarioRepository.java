package com.demo.avenidaveiculos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.entity.Perfil;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByPerfil(Perfil perfil);
}
