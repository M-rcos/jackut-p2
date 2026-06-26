package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando o login fornecido na criação de conta é
 * nulo ou composto apenas por espaços em branco.
 */
public class LoginInvalidoException extends JackutException {
    public LoginInvalidoException() {
        super("Login inválido.");
    }
}
