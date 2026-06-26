package br.ufal.ic.p2.jackut.model;

/**
 * Relacionamento de inimizade declarado por um usuário contra outro.
 *
 * <p>{@code origem} é quem declarou o inimigo, {@code destino} é o inimigo.
 * Enquanto esta declaração existir, o inimigo ({@code destino}) não pode:</p>
 * <ul>
 *   <li>adicionar {@code origem} como amigo;</li>
 *   <li>adicionar {@code origem} como ídolo;</li>
 *   <li>adicionar {@code origem} como paquera;</li>
 *   <li>enviar recados para {@code origem}.</li>
 * </ul>
 *
 * <p>A relação é unidirecional: declarar alguém como inimigo não implica
 * que o outro também o declarou.</p>
 */
public class RelacaoInimigo extends Relacionamento {

    /** Identificador do tipo usado na persistência. */
    public static final String TIPO = "inimigo";

    /**
     * @param origem  login de quem declara a inimizade.
     * @param destino login de quem é declarado inimigo.
     */
    public RelacaoInimigo(String origem, String destino) {
        super(origem, destino);
    }

    @Override
    public String getTipo() { return TIPO; }
}
