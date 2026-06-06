package br.ufal.ic.p2.jackut.exceptions;

public class UsuarioNaoPodeAdicionarASiMesmoException extends JackutException {
    public UsuarioNaoPodeAdicionarASiMesmoException() {
        super("Usu\u00e1rio n\u00e3o pode adicionar a si mesmo como amigo.");
    }
}
