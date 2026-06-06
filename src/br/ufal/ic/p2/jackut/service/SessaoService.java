package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException;
import br.ufal.ic.p2.jackut.model.Sessao;
import br.ufal.ic.p2.jackut.model.Usuario;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Gerencia sessões ativas. Sessões existem apenas em memória.
 */
public class SessaoService {

    private final UsuarioService usuarioService;
    private final Map<String, Sessao> sessoes;

    public SessaoService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        this.sessoes        = new HashMap<>();
    }

    /** Abre uma sessão e retorna seu ID único. */
    public String abrirSessao(String login, String senha) {
        Usuario usuario = usuarioService.autenticar(login, senha);
        String id = UUID.randomUUID().toString();
        sessoes.put(id, new Sessao(id, usuario));
        return id;
    }

    /**
     * Retorna o usuário da sessão.
     * @throws UsuarioNaoCadastradoException se a sessão não existir.
     */
    public Usuario getUsuarioDaSessao(String sessaoId) {
        if (sessaoId == null || sessaoId.trim().isEmpty()) throw new UsuarioNaoCadastradoException();
        Sessao sessao = sessoes.get(sessaoId);
        if (sessao == null) throw new UsuarioNaoCadastradoException();
        return sessao.getUsuario();
    }

    public void limpar() { sessoes.clear(); }
}
