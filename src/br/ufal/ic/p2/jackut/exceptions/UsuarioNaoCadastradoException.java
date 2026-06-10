package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando o usuario nao existe no sistema.
 */

public class UsuarioNaoCadastradoException extends JackutException {
    public UsuarioNaoCadastradoException() {
        super("Usuário não cadastrado.");
    }
}
