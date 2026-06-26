package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando um usuário tenta enviar um recado para si mesmo.
 */
public class UsuarioNaoPodeEnviarRecadoParaSiMesmoException extends JackutException {
    public UsuarioNaoPodeEnviarRecadoParaSiMesmoException() {
        super("Usuário não pode enviar recado para si mesmo.");
    }
}
