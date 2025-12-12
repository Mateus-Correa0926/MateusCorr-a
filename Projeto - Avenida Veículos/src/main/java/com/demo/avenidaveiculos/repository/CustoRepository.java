package com.demo.avenidaveiculos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.avenidaveiculos.entity.Custo;

@Repository
public interface CustoRepository extends JpaRepository<Custo, Long> {

    List<Custo> findByVeiculoPlacaOrderByDataCustoDesc(String placa);
}
