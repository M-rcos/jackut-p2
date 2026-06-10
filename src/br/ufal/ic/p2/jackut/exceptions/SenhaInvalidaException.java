package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando a senha informada e invalida.
 */

public class SenhaInvalidaException extends JackutException {
    public SenhaInvalidaException() {
        super("Senha inválida.");
    }
}
