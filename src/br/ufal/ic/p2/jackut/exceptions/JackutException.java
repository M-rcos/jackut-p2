package br.ufal.ic.p2.jackut.exceptions;

public abstract class JackutException extends RuntimeException {
    public JackutException(String mensagem) {
        super(mensagem);
    }
}
