package com.demo.avenidaveiculos.backup;

import java.time.LocalDateTime;
import java.util.List;

import com.demo.avenidaveiculos.entity.Usuario;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BackupDTO {

    private LocalDateTime dataGeracao;

    private List<Usuario> usuarios;

    private List<VeiculoBackupDTO> veiculos;
}
