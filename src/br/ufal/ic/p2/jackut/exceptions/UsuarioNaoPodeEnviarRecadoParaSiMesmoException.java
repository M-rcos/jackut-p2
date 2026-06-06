package br.ufal.ic.p2.jackut.exceptions;

public class UsuarioNaoPodeEnviarRecadoParaSiMesmoException extends JackutException {
    public UsuarioNaoPodeEnviarRecadoParaSiMesmoException() {
        super("Usu\u00e1rio n\u00e3o pode enviar recado para si mesmo.");
    }
}
