package br.com.frota.view;

import br.com.frota.controller.FrotaController;
import br.com.frota.repository.VeiculoRepository;
import br.com.frota.model.Carro;
import br.com.frota.model.Caminhao;
import br.com.frota.exception.PlacaInvalidaException;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        
        VeiculoRepository repository = new VeiculoRepository();
        FrotaController controller = new FrotaController(repository);
        String arquivoDestino = "frota.txt";

        System.out.println("=== Sistema de Gestão de Frota Corporativa ===");

        try {
           
            System.out.println("Registrando veículos...");
            controller.adicionarVeiculo(new Carro("ABC1234", 1500.0, 10000));
            controller.adicionarVeiculo(new Caminhao("XYZ9876", 5000.0, 15.5));
            
           
            System.out.println("Salvando dados no arquivo...");
            controller.salvarDados(arquivoDestino);
            System.out.println("Dados salvos com sucesso!\n");

         
            System.out.println("--- Relatório da Frota Salva ---");
            List<String> relatorio = controller.carregarRelatorio(arquivoDestino);
            for (String linha : relatorio) {
                System.out.println(linha);
            }

        } catch (PlacaInvalidaException e) {
            System.err.println("\n[ERRO DE VALIDAÇÃO] " + e.getMessage());
        } catch (IOException e) {
            System.err.println("\n[ERRO DE SISTEMA] Falha ao acessar o arquivo. Detalhes: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}