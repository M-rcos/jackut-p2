package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando a senha fornecida na criação de conta é
 * nula ou composta apenas por espaços em branco.
 */
public class SenhaInvalidaException extends JackutException {
    public SenhaInvalidaException() {
        super("Senha inválida.");
    }
}
