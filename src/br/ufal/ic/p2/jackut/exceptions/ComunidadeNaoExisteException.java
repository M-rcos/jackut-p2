package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta acessar ou interagir com uma
 * comunidade que não existe no sistema.
 */
public class ComunidadeNaoExisteException extends JackutException {
    public ComunidadeNaoExisteException() {
        super("Comunidade não existe.");
    }
}
