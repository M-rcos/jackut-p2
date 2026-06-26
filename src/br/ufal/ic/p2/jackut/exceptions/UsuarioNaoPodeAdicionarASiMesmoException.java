package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta adicionar a si mesmo como amigo.
 */
public class UsuarioNaoPodeAdicionarASiMesmoException extends JackutException {
    public UsuarioNaoPodeAdicionarASiMesmoException() {
        super("Usuário não pode adicionar a si mesmo como amigo.");
    }
}
