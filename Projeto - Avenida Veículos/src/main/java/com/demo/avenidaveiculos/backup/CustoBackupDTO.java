package com.demo.avenidaveiculos.backup;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.demo.avenidaveiculos.entity.CategoriaCusto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustoBackupDTO {

    private Long id;

    private CategoriaCusto categoria;
    private String descricao;
    private LocalDate dataCusto;
    private BigDecimal valor;
}
