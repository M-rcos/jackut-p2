package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta criar uma comunidade com um nome
 * que já está em uso no sistema.
 *
 * <p>O nome é a chave primária de uma comunidade: não podem
 * existir duas comunidades com o mesmo nome, independentemente
 * de quem seja o dono.</p>
 */
public class ComunidadeJaExisteException extends JackutException {
    public ComunidadeJaExisteException() {
        super("Comunidade com esse nome já existe.");
    }
}
