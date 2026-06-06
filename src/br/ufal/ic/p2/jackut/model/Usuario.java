package br.ufal.ic.p2.jackut.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa um usuário cadastrado no Jackut.
 * Contém credenciais, perfil editável, lista de amigos e convites pendentes.
 */
public class Usuario {

    private final String login;
    private final String senha;
    private final String nome;
    private final Perfil perfil;
    private final List<String> amigos;
    private final List<String> convitesEnviados;

    public Usuario(String login, String senha, String nome) {
        this.login            = login;
        this.senha            = senha;
        this.nome             = nome;
        this.perfil           = new Perfil();
        this.amigos           = new ArrayList<>();
        this.convitesEnviados = new ArrayList<>();
    }

    public String getLogin()  { return login; }
    public String getSenha()  { return senha; }
    public String getNome()   { return nome; }
    public Perfil getPerfil() { return perfil; }

    public List<String> getAmigos()           { return Collections.unmodifiableList(amigos); }
    public List<String> getConvitesEnviados() { return Collections.unmodifiableList(convitesEnviados); }

    public void adicionarAmigo(String login)          { amigos.add(login); }
    public void adicionarConviteEnviado(String login) { convitesEnviados.add(login); }
    public void removerConviteEnviado(String login)   { convitesEnviados.remove(login); }

    public boolean ehAmigo(String login)            { return amigos.contains(login); }
    public boolean enviouConvitePara(String login)  { return convitesEnviados.contains(login); }
}
