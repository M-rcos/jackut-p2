package br.ufal.ic.p2.jackut.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa uma comunidade do Jackut.
 *
 * <p>O nome é a chave primária: não podem existir duas comunidades
 * com o mesmo nome, independentemente de quem seja o dono.</p>
 *
 * <p>O dono é sempre o usuário que criou a comunidade e é
 * automaticamente inserido como primeiro membro. A lista de membros
 * preserva a ordem de entrada.</p>
 */
public class Comunidade {

    private final String       nome;
    private final String       descricao;
    private final String       dono;
    private final List<String> membros;

    /**
     * Constrói uma nova comunidade com o dono como único membro inicial.
     *
     * @param nome      nome único da comunidade (chave primária).
     * @param descricao descrição da comunidade.
     * @param dono      login do usuário criador, que se torna o primeiro membro.
     */
    public Comunidade(String nome, String descricao, String dono) {
        this.nome      = nome;
        this.descricao = descricao;
        this.dono      = dono;
        this.membros   = new ArrayList<>();
        this.membros.add(dono);
    }

    /** @return nome único desta comunidade. */
    public String getNome()      { return nome; }

    /** @return descrição desta comunidade. */
    public String getDescricao() { return descricao; }

    /** @return login do dono desta comunidade. */
    public String getDono()      { return dono; }

    /**
     * @return visão imutável da lista de membros, em ordem de entrada.
     */
    public List<String> getMembros() {
        return Collections.unmodifiableList(membros);
    }

    /**
     * Adiciona um novo membro à comunidade.
     *
     * @param login login do usuário a adicionar.
     */
    public void adicionarMembro(String login) { membros.add(login); }

    /**
     * Remove um membro da comunidade.
     * Chamado durante a remoção de conta de um membro.
     *
     * @param login login do usuário a remover.
     */
    public void removerMembro(String login) { membros.remove(login); }

    /**
     * @param  login login a verificar.
     * @return {@code true} se o login informado já é membro desta comunidade.
     */
    public boolean ehMembro(String login) { return membros.contains(login); }
}
