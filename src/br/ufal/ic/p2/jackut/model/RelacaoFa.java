package br.ufal.ic.p2.jackut.model;

/**
 * Relacionamento fã-ídolo entre dois usuários.
 *
 * <p>{@code origem} é o fã, {@code destino} é o ídolo.
 * A relação é unidirecional e pública: qualquer um pode
 * consultar os fãs de um usuário via {@code getFas}.
 * Não requer que os usuários sejam amigos.</p>
 */
public class RelacaoFa extends Relacionamento {

    /** Identificador do tipo usado na persistência. */
    public static final String TIPO = "fa";

    /**
     * @param fa    login do fã (quem declara o relacionamento).
     * @param idolo login do ídolo (quem recebe o relacionamento).
     */
    public RelacaoFa(String fa, String idolo) {
        super(fa, idolo);
    }

    @Override
    public String getTipo() { return TIPO; }
}
