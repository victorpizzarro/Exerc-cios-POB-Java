package br.com.frota.exception;

public class PlacaInvalidaException extends RuntimeException {
    public PlacaInvalidaException(String mensagem) {
        super(mensagem);
    }
}