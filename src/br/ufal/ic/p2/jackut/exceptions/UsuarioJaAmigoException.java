package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta adicionar como amigo alguém com
 * quem já existe uma amizade confirmada.
 */
public class UsuarioJaAmigoException extends JackutException {
    public UsuarioJaAmigoException() {
        super("Usuário já está adicionado como amigo.");
    }
}
