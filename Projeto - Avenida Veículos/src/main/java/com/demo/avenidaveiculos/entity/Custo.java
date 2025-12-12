package com.demo.avenidaveiculos.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "custo")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Custo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaCusto categoria;

    @Column(length = 255)
    private String descricao;
    
    @Column(name = "data_custo", nullable = false)
    private LocalDate dataCusto; 
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_veiculo", nullable = false)
    @JsonBackReference
    private Veiculo veiculo;
}
