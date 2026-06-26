package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta enviar um convite de amizade para alguém
 * para quem já foi enviado um convite ainda não aceito.
 *
 * <p>Distinta de {@link UsuarioJaAmigoException}: aqui a amizade
 * ainda não foi confirmada, apenas o convite está pendente.</p>
 */
public class UsuarioJaAmigoAguardandoException extends JackutException {
    public UsuarioJaAmigoAguardandoException() {
        super("Usuário já está adicionado como amigo, esperando aceitação do convite.");
    }
}
