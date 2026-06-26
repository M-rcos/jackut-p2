package br.ufal.ic.p2.jackut.model;

/**
 * Representa uma sessão ativa de um usuário no Jackut.
 *
 * <p>Sessões são criadas pelo comando {@code abrirSessao} e existem
 * apenas em memória durante a execução do sistema ? não são persistidas
 * entre execuções. Ao encerrar o sistema, todas as sessões se tornam
 * inválidas e o usuário precisa autenticar novamente.</p>
 *
 * <p>O ID de sessão é um UUID gerado por {@link java.util.UUID#randomUUID()},
 * que garante unicidade sem necessidade de controle sequencial manual.</p>
 */
public class Sessao {

    private final String  id;
    private final Usuario usuario;

    /**
     * Constrói uma sessão associando um ID único a um usuário autenticado.
     *
     * @param id      identificador único da sessão (UUID).
     * @param usuario usuário autenticado nesta sessão.
     */
    public Sessao(String id, Usuario usuario) {
        this.id      = id;
        this.usuario = usuario;
    }

    /**
     * @return identificador único desta sessão.
     */
    public String getId() { return id; }

    /**
     * @return usuário autenticado nesta sessão.
     */
    public Usuario getUsuario() { return usuario; }
}
