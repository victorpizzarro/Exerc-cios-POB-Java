package br.com.frota.model;

import br.com.frota.exception.PlacaInvalidaException;

public abstract class Veiculo {
    private String placa;
    private double custoFixo;

    public Veiculo(String placa, double custoFixo) {
        if (placa == null || placa.length() != 7) {
            throw new PlacaInvalidaException("Erro: A placa informada ('" + placa + "') não possui 7 caracteres.");
        }
        this.placa = placa;
        this.custoFixo = custoFixo;
    }

    public String getPlaca() {
        return placa;
    }

    public double getCustoFixo() {
        return custoFixo;
    }

    public abstract double calcularCustoTotal();
}