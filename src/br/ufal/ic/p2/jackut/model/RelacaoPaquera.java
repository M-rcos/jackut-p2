package br.ufal.ic.p2.jackut.model;

/**
 * Relacionamento de paquera entre dois usuários.
 *
 * <p>{@code origem} é quem declara a paquera, {@code destino} é a paquera.
 * A relação é unidirecional e <strong>privada</strong>: apenas o declarante
 * pode verificar suas próprias paqueras via {@code ehPaquera} e
 * {@code getPaqueras}.</p>
 *
 * <p>Se a paquera for mútua (os dois se adicionam mutuamente), o sistema
 * envia recados automáticos a ambos informando o match.</p>
 */
public class RelacaoPaquera extends Relacionamento {

    /** Identificador do tipo usado na persistência. */
    public static final String TIPO = "paquera";

    /**
     * @param origem  login de quem declara a paquera.
     * @param destino login de quem é declarado paquera.
     */
    public RelacaoPaquera(String origem, String destino) {
        super(origem, destino);
    }

    @Override
    public String getTipo() { return TIPO; }
}
