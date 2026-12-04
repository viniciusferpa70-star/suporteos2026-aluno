package com.curso.petshop.loja.application;

public class RecursoEmUsoException extends RuntimeException {

    public RecursoEmUsoException(String mensagem) {
        super(mensagem);
    }
}
