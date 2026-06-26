package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta ler um recado mas a fila de recados
 * do usuário está vazia.
 *
 * <p>Distinta de {@link NaoHaMensagensException}: recados são
 * mensagens privadas entre dois usuários; mensagens são enviadas
 * a comunidades.</p>
 */
public class NaoHaRecadosException extends JackutException {
    public NaoHaRecadosException() {
        super("Não há recados.");
    }
}
