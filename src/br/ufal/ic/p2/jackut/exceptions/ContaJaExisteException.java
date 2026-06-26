package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta criar um usuário com um login
 * que já está em uso no sistema.
 *
 * <p>O login é a chave primária de um usuário: não podem
 * existir dois usuários com o mesmo login.</p>
 */
public class ContaJaExisteException extends JackutException {
    public ContaJaExisteException() {
        super("Conta com esse nome já existe.");
    }
}
