package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando o login ja esta cadastrado.
 */

public class ContaJaExisteException extends JackutException {
    public ContaJaExisteException() {
        super("Conta com esse nome já existe.");
    }
}
