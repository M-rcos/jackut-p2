package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando o login nao atende aos requisitos.
 */

public class LoginInvalidoException extends JackutException {
    public LoginInvalidoException() {
        super("Login inválido.");
    }
}
