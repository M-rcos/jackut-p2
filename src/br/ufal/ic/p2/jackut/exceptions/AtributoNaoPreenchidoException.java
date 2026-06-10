package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando um atributo obrigatorio esta vazio.
 */

public class AtributoNaoPreenchidoException extends JackutException {
    public AtributoNaoPreenchidoException() {
        super("Atributo não preenchido.");
    }
}
