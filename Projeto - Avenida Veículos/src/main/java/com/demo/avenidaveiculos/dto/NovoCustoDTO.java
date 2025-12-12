package com.demo.avenidaveiculos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.demo.avenidaveiculos.entity.CategoriaCusto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovoCustoDTO {

    private CategoriaCusto categoria;
    private String descricao;
    private BigDecimal valor;
    private LocalDate dataCusto;
}
