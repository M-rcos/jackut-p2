package br.ufal.ic.p2.jackut.model;

/**
 * Representa um recado enviado de um usuário para outro.
 */
public class Recado {

    private final String remetente;
    private final String destinatario;
    private final String texto;

    public Recado(String remetente, String destinatario, String texto) {
        this.remetente    = remetente;
        this.destinatario = destinatario;
        this.texto        = texto;
    }

    public String getRemetente()    { return remetente; }
    public String getDestinatario() { return destinatario; }
    public String getTexto()        { return texto; }
}
