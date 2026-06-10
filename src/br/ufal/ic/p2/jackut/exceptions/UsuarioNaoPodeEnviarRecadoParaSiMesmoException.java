package br.ufal.ic.p2.jackut.exceptions;

/**
 * Excecao lancada quando o usuario tenta enviar recado para si mesmo.
 */

public class UsuarioNaoPodeEnviarRecadoParaSiMesmoException extends JackutException {
    public UsuarioNaoPodeEnviarRecadoParaSiMesmoException() {
        super("Usuário não pode enviar recado para si mesmo.");
    }
}
