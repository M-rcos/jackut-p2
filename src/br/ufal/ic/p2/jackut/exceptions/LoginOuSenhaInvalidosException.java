package br.ufal.ic.p2.jackut.exceptions;

/**
 * Lançada quando as credenciais fornecidas em {@code abrirSessao}
 * não correspondem a nenhum usuário cadastrado.
 *
 * <p>A mensagem não distingue qual campo está errado por razões de
 * segurança: forçar o atacante a adivinhar login e senha ao mesmo
 * tempo em vez de quebrá-los separadamente.</p>
 */
public class LoginOuSenhaInvalidosException extends JackutException {
    public LoginOuSenhaInvalidosException() {
        super("Login ou senha inválidos.");
    }
}
