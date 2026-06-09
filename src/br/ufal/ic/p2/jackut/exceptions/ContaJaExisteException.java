package br.ufal.ic.p2.jackut.exceptions;

public class ContaJaExisteException extends JackutException {
    public ContaJaExisteException() {
        super("Conta com esse nome já existe.");
    }
}
