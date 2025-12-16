package com.demo.avenidaveiculos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.demo.avenidaveiculos.entity.CategoriaCusto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtualizarCustoDTO {
    private CategoriaCusto categoria;
    private String descricao;
    private LocalDate dataCusto;
    private BigDecimal valor;
}
