package br.ufal.ic.p2.jackut.exceptions;

public class UsuarioNaoPodeEnviarRecadoParaSiMesmoException extends JackutException {
    public UsuarioNaoPodeEnviarRecadoParaSiMesmoException() {
        super("Usuário não pode enviar recado para si mesmo.");
    }
}
