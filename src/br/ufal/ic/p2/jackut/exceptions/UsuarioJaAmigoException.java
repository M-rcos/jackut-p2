package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando os usuarios ja sao amigos.
 */

public class UsuarioJaAmigoException extends JackutException {
    public UsuarioJaAmigoException() {
        super("Usuário já está adicionado como amigo.");
    }
}
