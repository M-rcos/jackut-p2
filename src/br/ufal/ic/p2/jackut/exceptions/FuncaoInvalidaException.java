package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta interagir com alguém que o
 * declarou como inimigo.
 *
 * <p>O inimigo bloqueia as seguintes ações do usuário bloqueado:
 * adicionar amigo, adicionar ídolo, adicionar paquera e enviar recado.
 * A mensagem inclui o nome de quem fez a declaração de inimizade,
 * conforme exigido pelo contrato de aceitação.</p>
 *
 * @see UsuarioJaAdicionadoComoInimigoException
 */
public class FuncaoInvalidaException extends JackutException {

    /**
     * @param nomeInimigo nome de exibição do usuário que declarou a inimizade.
     */
    public FuncaoInvalidaException(String nomeInimigo) {
        super("Função inválida: " + nomeInimigo + " é seu inimigo.");
    }
}
