package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta ler um atributo de perfil que ainda
 * não foi preenchido pelo usuário via {@code editarPerfil}.
 *
 * <p>O atributo {@code nome} nunca lança esta exceção, pois é
 * definido obrigatoriamente na criação da conta.</p>
 */
public class AtributoNaoPreenchidoException extends JackutException {
    public AtributoNaoPreenchidoException() {
        super("Atributo não preenchido.");
    }
}
