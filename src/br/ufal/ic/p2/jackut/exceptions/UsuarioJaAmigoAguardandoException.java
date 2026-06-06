package br.ufal.ic.p2.jackut.exceptions;

public class UsuarioJaAmigoAguardandoException extends JackutException {
    public UsuarioJaAmigoAguardandoException() {
        super("Usu\u00e1rio j\u00e1 est\u00e1 adicionado como amigo, esperando aceita\u00e7\u00e3o do convite.");
    }
}
