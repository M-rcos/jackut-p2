package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando uma operação referencia um usuário que não existe
 * no sistema, ou quando uma sessão inválida ou inexistente é utilizada.
 */
public class UsuarioNaoCadastradoException extends JackutException {
    public UsuarioNaoCadastradoException() {
        super("Usuário não cadastrado.");
    }
}
