package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta adicionar a si mesmo como ídolo,
 * o que o tornaria fã de si mesmo.
 */
public class UsuarioNaoPodeSerFaDeSiMesmoException extends JackutException {
    public UsuarioNaoPodeSerFaDeSiMesmoException() {
        super("Usuário não pode ser fã de si mesmo.");
    }
}
