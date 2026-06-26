package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta adicionar como ídolo alguém que
 * já foi declarado ídolo pelo mesmo usuário.
 */
public class UsuarioJaAdicionadoComoIdoloException extends JackutException {
    public UsuarioJaAdicionadoComoIdoloException() {
        super("Usuário já está adicionado como ídolo.");
    }
}
