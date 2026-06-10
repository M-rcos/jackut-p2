package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando a caixa de recados esta vazia.
 */

public class NaoHaRecadosException extends JackutException {
    public NaoHaRecadosException() {
        super("Não há recados.");
    }
}
