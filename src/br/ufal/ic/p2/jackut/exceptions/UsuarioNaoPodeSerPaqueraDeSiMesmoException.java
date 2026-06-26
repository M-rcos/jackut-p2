package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta se declarar paquera de si mesmo.
 */
public class UsuarioNaoPodeSerPaqueraDeSiMesmoException extends JackutException {
    public UsuarioNaoPodeSerPaqueraDeSiMesmoException() {
        super("Usuário não pode ser paquera de si mesmo.");
    }
}
