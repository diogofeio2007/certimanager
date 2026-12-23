package com.diogofeio.certimanager.domain.exception;

public class AcessoNegado extends RuntimeException {
    public AcessoNegado(String message) {
        super(message);
    }
}
