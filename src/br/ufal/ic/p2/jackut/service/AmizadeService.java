package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

import java.util.List;

/**
 * Serviço responsável pela lógica de amizades no Jackut.
 */
public class AmizadeService {

    private final UsuarioRepositorio repositorio;

    public AmizadeService(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Adiciona amigo ou envia convite.
     * @throws UsuarioNaoPodeAdicionarASiMesmoException se tentar adicionar a si mesmo.
     * @throws UsuarioNaoCadastradoException            se o alvo não existir.
     * @throws UsuarioJaAmigoException                  se já forem amigos.
     * @throws UsuarioJaAmigoAguardandoException        se o convite já foi enviado.
     */
    public void adicionarAmigo(Usuario solicitante, String loginAmigo) {
        if (solicitante.getLogin().equals(loginAmigo)) {
            throw new UsuarioNaoPodeAdicionarASiMesmoException();
        }
        Usuario alvo = repositorio.buscarPorLogin(loginAmigo);
        if (alvo == null) throw new UsuarioNaoCadastradoException();
        if (solicitante.ehAmigo(loginAmigo)) throw new UsuarioJaAmigoException();
        if (solicitante.enviouConvitePara(loginAmigo)) throw new UsuarioJaAmigoAguardandoException();

        if (alvo.enviouConvitePara(solicitante.getLogin())) {
            // Convite cruzado: confirmar amizade
            solicitante.adicionarAmigo(loginAmigo);
            alvo.adicionarAmigo(solicitante.getLogin());
            alvo.removerConviteEnviado(solicitante.getLogin());
        } else {
            solicitante.adicionarConviteEnviado(loginAmigo);
        }
    }

    /** Verifica se dois usuários são amigos confirmados. */
    public boolean ehAmigo(String login, String loginAmigo) {
        Usuario u = repositorio.buscarPorLogin(login);
        if (u == null) return false;
        return u.ehAmigo(loginAmigo);
    }

    /**
     * Retorna a lista de amigos no formato {login1,login2}.
     * @throws UsuarioNaoCadastradoException se o login não existir.
     */
    public String getAmigos(String login) {
        Usuario u = repositorio.buscarPorLogin(login);
        if (u == null) throw new UsuarioNaoCadastradoException();
        List<String> amigos = u.getAmigos();
        if (amigos.isEmpty()) return "{}";
        return "{" + String.join(",", amigos) + "}";
    }
}
