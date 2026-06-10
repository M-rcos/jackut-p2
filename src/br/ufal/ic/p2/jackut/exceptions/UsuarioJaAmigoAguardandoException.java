package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando ja existe um convite pendente.
 */

public class UsuarioJaAmigoAguardandoException extends JackutException {
    public UsuarioJaAmigoAguardandoException() {
        super("Usuário já está adicionado como amigo, esperando aceitação do convite.");
    }
}
