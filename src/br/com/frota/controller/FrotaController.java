package br.com.frota.controller;

import br.com.frota.model.Veiculo;
import br.com.frota.repository.VeiculoRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FrotaController {
    private List<Veiculo> frota;
    private VeiculoRepository repository;

    public FrotaController(VeiculoRepository repository) {
        this.frota = new ArrayList<>();
        this.repository = repository;
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        frota.add(veiculo);
    }
    
    public List<Veiculo> getFrota() {
        return frota;
    }

    public void salvarDados(String nomeArquivo) throws IOException {
        repository.salvarFrota(frota, nomeArquivo);
    }

    public List<String> carregarRelatorio(String nomeArquivo) throws IOException {
        return repository.lerDadosDoArquivo(nomeArquivo);
    }
}