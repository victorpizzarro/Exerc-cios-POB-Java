package br.com.frota.repository;

import br.com.frota.model.Veiculo;
import br.com.frota.model.Tributavel;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class VeiculoRepository {

    public void salvarFrota(List<Veiculo> frota, String nomeArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))) {
            for (Veiculo v : frota) {
                String tipo = v.getClass().getSimpleName();
                double ipva = (v instanceof Tributavel) ? ((Tributavel) v).calcularIPVA() : 0.0;
                
                String linha = String.format("Tipo: %s | Placa: %s | Custo Total: R$ %.2f | IPVA: R$ %.2f",
                        tipo, v.getPlaca(), v.calcularCustoTotal(), ipva);
                
                bw.write(linha);
                bw.newLine();
            }
        }
    }

    public List<String> lerDadosDoArquivo(String nomeArquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(nomeArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linhas.add(linha);
            }
        }
        return linhas;
    }
}