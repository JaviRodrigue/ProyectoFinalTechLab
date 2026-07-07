package com.techlab.exception;

public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String producto, Integer disponible, Integer solicitado) {
        super("Stock insuficiente para '" + producto + "'. Disponible: " + disponible + ", solicitado: " + solicitado);
    }
}
