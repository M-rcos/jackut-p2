package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando as credenciais estao incorretas.
 */

public class LoginOuSenhaInvalidosException extends JackutException {
    public LoginOuSenhaInvalidosException() {
        super("Login ou senha inválidos.");
    }
}
