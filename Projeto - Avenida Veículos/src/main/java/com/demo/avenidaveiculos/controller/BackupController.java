package com.demo.avenidaveiculos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.demo.avenidaveiculos.entity.Perfil;
import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.repository.UsuarioRepository;
import com.demo.avenidaveiculos.service.BackupService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/backup")
@RequiredArgsConstructor
@CrossOrigin("*")
public class BackupController {

    private final BackupService backupService;
    private final UsuarioRepository usuarioRepository;

    @SuppressWarnings("null")
    private Usuario validarAdmin(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas administradores podem acessar backups");
        }
        return usuario;
    }


    //POST http://localhost:8080/backup/manual - teste postaman

    @PostMapping("/manual")
    public ResponseEntity<String> backupManual(
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarAdmin(usuarioId);
        String nomeArquivo = backupService.gerarBackupManual();
        return ResponseEntity.ok("Backup gerado com sucesso: " + nomeArquivo);
    }


    //GET http://localhost:8080/backup/files - teste postaman
    
    @GetMapping("/files")
    public ResponseEntity<List<String>> listarArquivos(
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarAdmin(usuarioId);
        return ResponseEntity.ok(backupService.listarArquivosBackup());
    }

    //POST http://localhost:8080/backup/restore?fileName=NOMEDOARQUIVO.json - teste postaman
    @PostMapping("/restore")
    public ResponseEntity<String> restaurar(
            @RequestParam String fileName,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarAdmin(usuarioId);
        backupService.restaurar(fileName);
        return ResponseEntity.ok("Backup restaurado com sucesso a partir de: " + fileName);
    }
}
