package com.demo.avenidaveiculos.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovoVeiculoDTO {

    private String placa;
    private String modelo;
    private Integer ano;
    private BigDecimal valorVenda;
}
