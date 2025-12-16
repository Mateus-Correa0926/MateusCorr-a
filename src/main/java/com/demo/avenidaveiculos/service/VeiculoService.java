package com.demo.avenidaveiculos.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.avenidaveiculos.dto.NovoCustoDTO;
import com.demo.avenidaveiculos.dto.NovoVeiculoDTO;
import com.demo.avenidaveiculos.entity.Custo;
import com.demo.avenidaveiculos.entity.Veiculo;
import com.demo.avenidaveiculos.repository.CustoRepository;
import com.demo.avenidaveiculos.repository.VeiculoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.demo.avenidaveiculos.dto.AtualizarCustoDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final CustoRepository custoRepository;

    @Transactional
    public Veiculo criar(NovoVeiculoDTO dto) {
        veiculoRepository.findByPlaca(dto.getPlaca())
                .ifPresent(v -> {
                    throw new RuntimeException("Já existe veículo cadastrado com essa placa");
                });

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(dto.getPlaca());
        veiculo.setModelo(dto.getModelo());
        veiculo.setAno(dto.getAno());
        veiculo.setValorVenda(dto.getValorVenda());

        return veiculoRepository.save(veiculo);
    }

    @Transactional(readOnly = true)
    public List<Veiculo> listarTodos() {
        return veiculoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Veiculo buscarPorPlaca(String placa) {
        return veiculoRepository.findByPlaca(placa)
                .orElseThrow(() -> new RuntimeException("Veículo não encontrado"));
    }

    @Transactional
    public Veiculo atualizar(String placa, NovoVeiculoDTO dto) {
        Veiculo veiculo = buscarPorPlaca(placa);

        veiculo.setModelo(dto.getModelo());
        veiculo.setAno(dto.getAno());
        veiculo.setValorVenda(dto.getValorVenda());

        return veiculoRepository.save(veiculo);
    }

    @Transactional
    public Custo adicionarCusto(String placa, NovoCustoDTO dto) {
        Veiculo veiculo = buscarPorPlaca(placa);

        Custo custo = new Custo();
        custo.setCategoria(dto.getCategoria());
        custo.setDescricao(dto.getDescricao());
        custo.setValor(dto.getValor());

        LocalDate data = dto.getDataCusto() != null ? dto.getDataCusto() : LocalDate.now();
        custo.setDataCusto(data);

        custo.setVeiculo(veiculo);

        custoRepository.save(custo);
        veiculo.getCustos().add(custo);

        return custo;
    }

    @SuppressWarnings("null")
    @Transactional
    public void removerCusto(Long custoId) {
        Custo custo = custoRepository.findById(custoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Custo não encontrado"));

        custoRepository.delete(custo);
    }

    @SuppressWarnings("null")
    @Transactional
    public Custo atualizarCusto(Long custoId, AtualizarCustoDTO dto) {
        Custo custo = custoRepository.findById(custoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Custo não encontrado"));

        // Atualiza campos (mantém o veículo como está)
        if (dto.getCategoria() != null)
            custo.setCategoria(dto.getCategoria());
        if (dto.getDescricao() != null)
            custo.setDescricao(dto.getDescricao());
        if (dto.getDataCusto() != null)
            custo.setDataCusto(dto.getDataCusto());
        if (dto.getValor() != null)
            custo.setValor(dto.getValor());

        return custoRepository.save(custo);
    }

}
