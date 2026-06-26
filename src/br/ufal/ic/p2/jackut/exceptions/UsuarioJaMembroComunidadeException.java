package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta se adicionar a uma comunidade
 * da qual já é membro.
 *
 * <p>O dono é automaticamente membro ao criar a comunidade, portanto
 * esta exceção também é lançada se o dono tentar se adicionar
 * novamente à própria comunidade.</p>
 */
public class UsuarioJaMembroComunidadeException extends JackutException {
    public UsuarioJaMembroComunidadeException() {
        super("Usuario já faz parte dessa comunidade.");
    }
}
