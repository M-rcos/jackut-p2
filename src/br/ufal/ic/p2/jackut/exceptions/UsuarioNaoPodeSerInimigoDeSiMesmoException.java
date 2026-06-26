package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta declarar a si mesmo como inimigo.
 */
public class UsuarioNaoPodeSerInimigoDeSiMesmoException extends JackutException {
    public UsuarioNaoPodeSerInimigoDeSiMesmoException() {
        super("Usuário não pode ser inimigo de si mesmo.");
    }
}
