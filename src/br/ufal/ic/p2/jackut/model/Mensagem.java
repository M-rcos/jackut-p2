package br.ufal.ic.p2.jackut.model;

/**
 * Representa uma cópia de mensagem de comunidade para um destinatário específico.
 *
 * <p>Quando um usuário envia uma mensagem a uma comunidade, o sistema
 * aplica fan-out no envio: uma instância de {@code Mensagem} é criada
 * para cada membro da comunidade no momento do envio. Assim, cada
 * membro possui sua própria cópia na fila, consumida de forma
 * independente ? sem interferir na leitura dos demais.</p>
 *
 * <p>Distinto de {@link Recado}: recados são privados entre dois
 * usuários; mensagens partem de uma comunidade e são replicadas.</p>
 */
public class Mensagem {

    private final String comunidade;
    private final String destinatario;
    private final String texto;

    /**
     * Constrói uma mensagem imutável para um destinatário específico.
     *
     * @param comunidade   nome da comunidade de origem.
     * @param destinatario login do membro que deve receber esta cópia.
     * @param texto        conteúdo da mensagem.
     */
    public Mensagem(String comunidade, String destinatario, String texto) {
        this.comunidade   = comunidade;
        this.destinatario = destinatario;
        this.texto        = texto;
    }

    /** @return nome da comunidade de origem. */
    public String getComunidade()   { return comunidade; }

    /** @return login do destinatário desta cópia. */
    public String getDestinatario() { return destinatario; }

    /** @return conteúdo da mensagem. */
    public String getTexto()        { return texto; }
}
