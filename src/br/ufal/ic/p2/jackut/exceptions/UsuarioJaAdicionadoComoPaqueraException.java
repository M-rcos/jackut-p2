package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta adicionar como paquera alguém que
 * já foi declarado paquera pelo mesmo usuário.
 */
public class UsuarioJaAdicionadoComoPaqueraException extends JackutException {
    public UsuarioJaAdicionadoComoPaqueraException() {
        super("Usuário já está adicionado como paquera.");
    }
}
