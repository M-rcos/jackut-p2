package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando se tenta ler uma mensagem de comunidade mas
 * a fila do usuário está vazia.
 *
 * <p>Distinta de {@link NaoHaRecadosException}: mensagens são
 * enviadas a comunidades e replicadas a todos os membros;
 * recados são privados entre dois usuários.</p>
 */
public class NaoHaMensagensException extends JackutException {
    public NaoHaMensagensException() {
        super("Não há mensagens.");
    }
}
