package com.demo.avenidaveiculos.backup;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoBackupDTO {

    private Long id;

    private String placa;
    private String modelo;
    private Integer ano;
    private BigDecimal valorVenda;
    private List<CustoBackupDTO> custos;
}
