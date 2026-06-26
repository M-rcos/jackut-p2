package br.ufal.ic.p2.jackut.model;

/**
 * Representa um recado privado enviado de um usuário para outro.
 *
 * <p>Recados formam uma fila FIFO por destinatário: o primeiro a
 * ser enviado é o primeiro a ser lido. Cada leitura consome o
 * recado, que é removido da fila.</p>
 *
 * <p>Distinto de {@link Mensagem}: recados são sempre privados
 * entre dois usuários. Mensagens são enviadas a comunidades e
 * replicadas para todos os membros.</p>
 */
public class Recado {

    private final String remetente;
    private final String destinatario;
    private final String texto;

    /**
     * Constrói um recado imutável.
     *
     * @param remetente    login de quem enviou o recado.
     * @param destinatario login de quem deve receber o recado.
     * @param texto        conteúdo do recado.
     */
    public Recado(String remetente, String destinatario, String texto) {
        this.remetente    = remetente;
        this.destinatario = destinatario;
        this.texto        = texto;
    }

    /** @return login do remetente. */
    public String getRemetente()    { return remetente; }

    /** @return login do destinatário. */
    public String getDestinatario() { return destinatario; }

    /** @return conteúdo do recado. */
    public String getTexto()        { return texto; }
}
