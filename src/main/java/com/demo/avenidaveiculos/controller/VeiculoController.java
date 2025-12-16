package com.demo.avenidaveiculos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import com.demo.avenidaveiculos.dto.AtualizarCustoDTO;

import com.demo.avenidaveiculos.dto.NovoCustoDTO;
import com.demo.avenidaveiculos.dto.NovoVeiculoDTO;
import com.demo.avenidaveiculos.entity.Custo;
import com.demo.avenidaveiculos.entity.Perfil;
import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.entity.Veiculo;
import com.demo.avenidaveiculos.repository.UsuarioRepository;
import com.demo.avenidaveiculos.service.VeiculoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/veiculos")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VeiculoController {

    private final VeiculoService veiculoService;
    private final UsuarioRepository usuarioRepository;

    @SuppressWarnings("null")
    private Usuario validarUsuarioLogado(Long usuarioId, boolean exigirAdmin) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        if (exigirAdmin && usuario.getPerfil() != Perfil.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Apenas administradores podem realizar esta operação");
        }
        return usuario;
    }

    @GetMapping
    public ResponseEntity<List<Veiculo>> listarTodos(
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarUsuarioLogado(usuarioId, false);
        List<Veiculo> veiculos = veiculoService.listarTodos();
        return ResponseEntity.ok(veiculos);
    }

    @GetMapping("/export")
    public void exportarPlanilha(
            @RequestHeader("X-USER-ID") Long usuarioId,
            HttpServletResponse response) throws IOException {

        // Só amin pode exportar
        validarUsuarioLogado(usuarioId, true);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"veiculos_custos.csv\"");

        List<Veiculo> veiculos = veiculoService.listarTodos();

        try (PrintWriter writer = response.getWriter()) {
            // Cabeçalho da planilha
            writer.println("placa;modelo;ano;valorVenda;idCusto;categoria;descricao;dataCusto;valorCusto");

            for (Veiculo v : veiculos) {
                String placa = v.getPlaca() != null ? v.getPlaca() : "";
                String modelo = v.getModelo() != null ? v.getModelo() : "";
                String ano = v.getAno() != null ? v.getAno().toString() : "";
                String valorVenda = v.getValorVenda() != null ? v.getValorVenda().toString() : "";

                List<Custo> custos = v.getCustos();

                if (custos == null || custos.isEmpty()) {
                    writer.printf("%s;%s;%s;%s;;;;;%n",
                            placa,
                            modelo,
                            ano,
                            valorVenda);
                } else {
                    for (Custo c : custos) {
                        String idCusto = c.getId() != null ? c.getId().toString() : "";
                        String categoria = c.getCategoria() != null ? c.getCategoria().name() : "";
                        String descricao = c.getDescricao() != null
                                ? c.getDescricao().replace(";", ",")
                                : "";
                        String dataCusto = c.getDataCusto() != null ? c.getDataCusto().toString() : "";
                        String valorCusto = c.getValor() != null ? c.getValor().toString() : "";

                        writer.printf("%s;%s;%s;%s;%s;%s;%s;%s;%s%n",
                                placa,
                                modelo,
                                ano,
                                valorVenda,
                                idCusto,
                                categoria,
                                descricao,
                                dataCusto,
                                valorCusto);
                    }
                }
            }
        }
    }

    @GetMapping("/{placa}")
    public ResponseEntity<Veiculo> buscarPorPlaca(
            @PathVariable String placa,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarUsuarioLogado(usuarioId, false);
        try {
            Veiculo veiculo = veiculoService.buscarPorPlaca(placa);
            return ResponseEntity.ok(veiculo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @RequestBody NovoVeiculoDTO dto,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        // só admin pode criar veículo
        validarUsuarioLogado(usuarioId, true);

        try {
            Veiculo criado = veiculoService.criar(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(criado);
        } catch (RuntimeException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Erro ao cadastrar veículo";
            if (msg.toLowerCase().contains("placa")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
            }
            return ResponseEntity.badRequest().body(msg);
        }
    }

    @PutMapping("/{placa}")
    public ResponseEntity<?> atualizar(
            @PathVariable String placa,
            @RequestBody NovoVeiculoDTO dto,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        // so admin pode atualizar veículo
        validarUsuarioLogado(usuarioId, true);

        try {
            Veiculo atualizado = veiculoService.atualizar(placa, dto);
            return ResponseEntity.ok(atualizado);
        } catch (RuntimeException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Erro ao atualizar veículo";
            if (msg.toLowerCase().contains("não encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
            }
            return ResponseEntity.badRequest().body(msg);
        }
    }

    @PostMapping("/{placa}/custos")
    public ResponseEntity<?> adicionarCusto(
            @PathVariable String placa,
            @RequestBody NovoCustoDTO dto,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        // todos podem adicionar custo
        validarUsuarioLogado(usuarioId, false);

        try {
            Custo custo = veiculoService.adicionarCusto(placa, dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(custo);
        } catch (RuntimeException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Erro ao adicionar custo";
            if (msg.toLowerCase().contains("não encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
            }
            return ResponseEntity.badRequest().body(msg);
        }
    }

    @DeleteMapping("/custos/{id}")
    public ResponseEntity<Void> removerCusto(
            @PathVariable Long id,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarUsuarioLogado(usuarioId, false); // todos podem
        veiculoService.removerCusto(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/custos/{id}")
    public ResponseEntity<Custo> atualizarCusto(
            @PathVariable Long id,
            @RequestBody AtualizarCustoDTO dto,
            @RequestHeader("X-USER-ID") Long usuarioId) {

        validarUsuarioLogado(usuarioId, false); // todos podem
        Custo atualizado = veiculoService.atualizarCusto(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    // GET http://localhost:8080/veiculos/ping - teste postaman
    @GetMapping("/ping")
    public String ping(@RequestHeader("X-USER-ID") Long usuarioId) {
        validarUsuarioLogado(usuarioId, false);
        return "API de Veículos está no ar ";
    }
}
