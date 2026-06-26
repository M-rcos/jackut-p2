package br.ufal.ic.p2.jackut.model;

/**
 * Base abstrata da hierarquia de relacionamentos do Jackut.
 *
 * <p>Um relacionamento tem sempre uma direção: {@code origem} é quem
 * declarou o relacionamento, {@code destino} é quem o recebe.
 * Os três subtipos concretos são:</p>
 * <ul>
 *   <li>{@link RelacaoFa} ? relação fã-ídolo (pública);</li>
 *   <li>{@link RelacaoPaquera} ? relação de paquera (privada);</li>
 *   <li>{@link RelacaoInimigo} ? relação de inimizade (bloqueia interações).</li>
 * </ul>
 *
 * <p>O método {@link #getTipo()} é usado pelo
 * {@link br.ufal.ic.p2.jackut.persistence.RelacionamentoRepositorio}
 * para serializar e recriar o subtipo correto sem usar {@code instanceof}.</p>
 */
public abstract class Relacionamento {

    private final String origem;
    private final String destino;

    /**
     * @param origem  login de quem declarou o relacionamento.
     * @param destino login de quem recebe o relacionamento.
     */
    protected Relacionamento(String origem, String destino) {
        this.origem  = origem;
        this.destino = destino;
    }

    /** @return login de quem declarou o relacionamento. */
    public String getOrigem()  { return origem; }

    /** @return login de quem recebe o relacionamento. */
    public String getDestino() { return destino; }

    /**
     * Identificador do tipo concreto deste relacionamento.
     * Usado pela camada de persistência como discriminador
     * para serialização e desserialização polimórfica.
     *
     * @return string identificadora do subtipo.
     */
    public abstract String getTipo();
}
