package br.ufal.ic.p2.jackut.model;

/**
 * Representa uma sessão ativa de um usuário.
 * Sessões existem apenas em memória e não são persistidas.
 */
public class Sessao {

    private final String id;
    private final Usuario usuario;

    public Sessao(String id, Usuario usuario) {
        this.id      = id;
        this.usuario = usuario;
    }

    public String getId()       { return id; }
    public Usuario getUsuario() { return usuario; }
}
