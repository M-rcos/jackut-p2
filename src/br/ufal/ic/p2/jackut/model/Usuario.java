package br.ufal.ic.p2.jackut.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa um usuário cadastrado no Jackut.
 *
 * <p>Encapsula as credenciais de acesso, o perfil editável com
 * atributos arbitrários, a lista de amigos confirmados, os convites
 * de amizade pendentes e as comunidades das quais o usuário participa.</p>
 *
 * <p>Todas as coleções são expostas externamente apenas como visões
 * imutáveis ({@link Collections#unmodifiableList}), garantindo que
 * qualquer modificação passe pelos métodos de domínio desta classe.
 * As listas internas são mutáveis para que os serviços possam
 * manipulá-las via os métodos fornecidos.</p>
 */
public class Usuario {

    private final String login;
    private final String senha;
    private final String nome;
    private final Perfil perfil;

    /** Logins dos amigos confirmados, em ordem de confirmação. */
    private final List<String> amigos;

    /** Logins para os quais este usuário enviou convite ainda não aceito. */
    private final List<String> convitesEnviados;

    /** Nomes das comunidades das quais participa, na ordem em que se associou. */
    private final List<String> comunidades;

    /**
     * Constrói um novo usuário com credenciais e nome.
     * O perfil começa vazio e todas as listas começam vazias.
     *
     * @param login login único do usuário no sistema.
     * @param senha senha de acesso.
     * @param nome  nome de exibição (pode ser string vazia).
     */
    public Usuario(String login, String senha, String nome) {
        this.login            = login;
        this.senha            = senha;
        this.nome             = nome;
        this.perfil           = new Perfil();
        this.amigos           = new ArrayList<>();
        this.convitesEnviados = new ArrayList<>();
        this.comunidades      = new ArrayList<>();
    }

    /** @return login único deste usuário. */
    public String getLogin()  { return login; }

    /** @return senha de acesso deste usuário. */
    public String getSenha()  { return senha; }

    /** @return nome de exibição deste usuário. */
    public String getNome()   { return nome; }

    /** @return perfil com os atributos editáveis deste usuário. */
    public Perfil getPerfil() { return perfil; }

    // -------------------------------------------------------------------------
    // Amigos
    // -------------------------------------------------------------------------

    /**
     * @return visão imutável dos amigos confirmados, em ordem de confirmação.
     */
    public List<String> getAmigos() {
        return Collections.unmodifiableList(amigos);
    }

    /**
     * Adiciona um login à lista de amigos confirmados.
     *
     * @param login login do novo amigo.
     */
    public void adicionarAmigo(String login) { amigos.add(login); }

    /**
     * Remove um login da lista de amigos confirmados.
     * Chamado durante a remoção de conta do amigo.
     *
     * @param login login do amigo a remover.
     */
    public void removerAmigo(String login) { amigos.remove(login); }

    /**
     * @param  login login a verificar.
     * @return {@code true} se o login informado é amigo confirmado.
     */
    public boolean ehAmigo(String login) { return amigos.contains(login); }

    // -------------------------------------------------------------------------
    // Convites pendentes
    // -------------------------------------------------------------------------

    /**
     * @return visão imutável dos convites de amizade enviados e ainda pendentes.
     */
    public List<String> getConvitesEnviados() {
        return Collections.unmodifiableList(convitesEnviados);
    }

    /**
     * Registra o envio de um convite de amizade para o login informado.
     *
     * @param login login do destinatário do convite.
     */
    public void adicionarConviteEnviado(String login) { convitesEnviados.add(login); }

    /**
     * Remove um convite pendente após aceitação ou remoção do alvo.
     *
     * @param login login do destinatário cujo convite deve ser removido.
     */
    public void removerConviteEnviado(String login) { convitesEnviados.remove(login); }

    /**
     * @param  login login a verificar.
     * @return {@code true} se há convite de amizade pendente para esse login.
     */
    public boolean enviouConvitePara(String login) { return convitesEnviados.contains(login); }

    // -------------------------------------------------------------------------
    // Comunidades
    // -------------------------------------------------------------------------

    /**
     * @return visão imutável das comunidades, na ordem em que o usuário
     *         se associou (por criação ou entrada).
     */
    public List<String> getComunidades() {
        return Collections.unmodifiableList(comunidades);
    }

    /**
     * Registra a associação do usuário a uma comunidade.
     * Chamado tanto na criação (como dono) quanto na entrada como membro.
     *
     * @param nomeComunidade nome da comunidade.
     */
    public void adicionarComunidade(String nomeComunidade) { comunidades.add(nomeComunidade); }

    /**
     * Remove uma comunidade da lista de participações.
     * Chamado quando a comunidade é excluída ou o usuário é removido do sistema.
     *
     * @param nomeComunidade nome da comunidade a remover.
     */
    public void removerComunidade(String nomeComunidade) { comunidades.remove(nomeComunidade); }

    /**
     * @param  nomeComunidade nome da comunidade a verificar.
     * @return {@code true} se o usuário já participa desta comunidade.
     */
    public boolean participaDeComunidade(String nomeComunidade) {
        return comunidades.contains(nomeComunidade);
    }
}
