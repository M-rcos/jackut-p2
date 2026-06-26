package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta declarar como inimigo alguém que
 * já foi declarado inimigo pelo mesmo usuário.
 */
public class UsuarioJaAdicionadoComoInimigoException extends JackutException {
    public UsuarioJaAdicionadoComoInimigoException() {
        super("Usuário já está adicionado como inimigo.");
    }
}
