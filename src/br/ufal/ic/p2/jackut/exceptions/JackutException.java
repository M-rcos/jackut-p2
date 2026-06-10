package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao base para todo o sistema Jackut.
 */

public abstract class JackutException extends RuntimeException {
    public JackutException(String mensagem) {
        super(mensagem);
    }
}
