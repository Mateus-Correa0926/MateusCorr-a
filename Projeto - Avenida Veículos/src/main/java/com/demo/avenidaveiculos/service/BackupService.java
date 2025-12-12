package com.demo.avenidaveiculos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.avenidaveiculos.backup.BackupDTO;
import com.demo.avenidaveiculos.backup.CustoBackupDTO;
import com.demo.avenidaveiculos.backup.VeiculoBackupDTO;
import com.demo.avenidaveiculos.entity.Custo;
import com.demo.avenidaveiculos.entity.Usuario;
import com.demo.avenidaveiculos.entity.Veiculo;
import com.demo.avenidaveiculos.repository.CustoRepository;
import com.demo.avenidaveiculos.repository.UsuarioRepository;
import com.demo.avenidaveiculos.repository.VeiculoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackupService {

    private final UsuarioRepository usuarioRepository;
    private final VeiculoRepository veiculoRepository;
    private final CustoRepository custoRepository;

    private final ObjectMapper objectMapper;

    private final Path backupDir = Paths.get("backups");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(backupDir);
            log.info("Pasta de backups: {}", backupDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("Erro ao criar pasta de backups", e);
        }
    }

    
    //Backup diário automático todo dia às 02:00.
     
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional(readOnly = true)
    public void gerarBackupDiario() {
        try {
            String file = gerarBackup("backup_diario");
            log.info("Backup diário gerado: {}", file);
        } catch (Exception e) {
            log.error("Erro ao gerar backup diário", e);
        }
    }

    //Backup manual pelo controller.
    @Transactional(readOnly = true)
    public String gerarBackupManual() {
        return gerarBackup("backup_manual");
    }

    // Função central que monta o DTO e escreve o JSON no disco.
     
    @Transactional(readOnly = true)
    protected String gerarBackup(String prefixo) {
        try {
            LocalDateTime agora = LocalDateTime.now();
            String timestamp = agora.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = prefixo + "_" + timestamp + ".json";

            //Buscar dados do banco
            List<Usuario> usuarios = usuarioRepository.findAll();
            List<Veiculo> veiculos = veiculoRepository.findAll();

            //Montar DTO de veículos com custos
            List<VeiculoBackupDTO> veiculosDto = veiculos.stream()
                    .map(v -> {
                        List<CustoBackupDTO> custosDto = v.getCustos().stream()
                                .map(c -> new CustoBackupDTO(
                                        c.getId(),
                                        c.getCategoria(),
                                        c.getDescricao(),
                                        c.getDataCusto(),
                                        c.getValor()))
                                .collect(Collectors.toList());

                        return new VeiculoBackupDTO(
                                v.getId(),
                                v.getPlaca(),
                                v.getModelo(),
                                v.getAno(),
                                v.getValorVenda(),
                                custosDto);
                    })
                    .collect(Collectors.toList());

            //Montar DTO raiz do backup
            BackupDTO backup = new BackupDTO(
                    agora,
                    usuarios,
                    veiculosDto);

            //Gravar arquivo JSON
            Path destino = backupDir.resolve(fileName);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(destino.toFile(), backup);

            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar backup: " + e.getMessage(), e);
        }
    }

    // listar arquivos de backup disponíveis
    public List<String> listarArquivosBackup() {
        try {
            if (!Files.exists(backupDir)) {
                return List.of();
            }

            return Files.list(backupDir)
                    .filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted(Comparator.reverseOrder()) 
                    .collect(Collectors.toList());

        } catch (IOException e) {
            throw new RuntimeException("Erro ao listar arquivos de backup: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("null")
    @Transactional
    public void restaurar(String fileName) {
        try {
            Path arquivo = backupDir.resolve(fileName);

            // confirma o caminho absoluto para o log
            log.info("Tentando restaurar backup do arquivo: {}", arquivo.toAbsolutePath());

            if (!Files.exists(arquivo)) {
                throw new RuntimeException(
                        "Arquivo de backup não encontrado: " + arquivo.toAbsolutePath());
            }

            BackupDTO backup = objectMapper.readValue(arquivo.toFile(), BackupDTO.class);

            // mantem o usuario para nãio quebrar o backup
            custoRepository.deleteAll();
            veiculoRepository.deleteAll();

            for (VeiculoBackupDTO vdto : backup.getVeiculos()) {

                if (vdto.getPlaca() == null || vdto.getModelo() == null) {
                    log.warn("Veículo no backup sem placa/modelo, ignorando: {}", vdto);
                    continue;
                }

                Veiculo veiculo = new Veiculo();
                veiculo.setPlaca(vdto.getPlaca());
                veiculo.setModelo(vdto.getModelo());
                veiculo.setAno(vdto.getAno());
                veiculo.setValorVenda(vdto.getValorVenda());

                veiculo.setCustos(new ArrayList<>());
                Veiculo veiculoSalvo = veiculoRepository.save(veiculo);

                List<Custo> custos = new ArrayList<>();
                if (vdto.getCustos() != null) {
                    for (CustoBackupDTO cdto : vdto.getCustos()) {

                        if (cdto.getDataCusto() == null || cdto.getValor() == null) {
                            log.warn("Custo no backup com data/valor nulos, ignorando: {}", cdto);
                            continue;
                        }

                        Custo c = new Custo();
                        c.setCategoria(cdto.getCategoria());
                        c.setDescricao(cdto.getDescricao());
                        c.setDataCusto(cdto.getDataCusto());
                        c.setValor(cdto.getValor());
                        c.setVeiculo(veiculoSalvo);
                        custos.add(c);
                    }
                }
                custoRepository.saveAll(custos);
            }

        } catch (Exception e) {
            log.error("Erro ao restaurar backup: " + e.getMessage(), e);
            throw new RuntimeException("Erro ao restaurar backup: " + e.getMessage(), e);
        }
    }

}
