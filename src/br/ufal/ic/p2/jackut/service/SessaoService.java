package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException;
import br.ufal.ic.p2.jackut.model.Sessao;
import br.ufal.ic.p2.jackut.model.Usuario;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Serviço responsável pelo gerenciamento de sessões ativas.
 *
 * <p>Sessões são criadas por {@code abrirSessao} e existem apenas em
 * memória durante a execução ? não são persistidas entre execuções.
 * O ID de sessão é um UUID gerado por {@link UUID#randomUUID()},
 * garantindo unicidade sem controle sequencial manual.</p>
 *
 * <p>É o único serviço que conhece o conceito de sessão. Os demais
 * serviços que precisam do usuário autenticado dependem deste serviço
 * para resolver o ID em um {@link Usuario}, mantendo essa
 * responsabilidade fora da {@code Facade}.</p>
 */
public class SessaoService {

    private final UsuarioService      usuarioService;
    private final Map<String, Sessao> sessoes;

    /**
     * @param usuarioService serviço de usuários, usado para autenticar
     *                       na abertura de sessão.
     */
    public SessaoService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        this.sessoes        = new HashMap<>();
    }

    /**
     * Autentica o usuário e abre uma nova sessão.
     *
     * @param  login login do usuário.
     * @param  senha senha do usuário.
     * @return ID único da sessão criada (UUID).
     * @throws br.ufal.ic.p2.jackut.exceptions.LoginOuSenhaInvalidosException
     *         se as credenciais forem inválidas.
     */
    public String abrirSessao(String login, String senha) {
        Usuario usuario = usuarioService.autenticar(login, senha);
        String id = UUID.randomUUID().toString();
        sessoes.put(id, new Sessao(id, usuario));
        return id;
    }

    /**
     * Retorna o usuário associado ao ID de sessão informado.
     *
     * @param  sessaoId ID da sessão a consultar.
     * @return usuário autenticado nesta sessão.
     * @throws UsuarioNaoCadastradoException se o ID for nulo, vazio
     *         ou não corresponder a nenhuma sessão ativa.
     */
    public Usuario getUsuarioDaSessao(String sessaoId) {
        if (sessaoId == null || sessaoId.trim().isEmpty())
            throw new UsuarioNaoCadastradoException();
        Sessao sessao = sessoes.get(sessaoId);
        if (sessao == null) throw new UsuarioNaoCadastradoException();
        return sessao.getUsuario();
    }

    /**
     * Invalida todas as sessões abertas para o login informado.
     * Chamado pelo {@code RemocaoContaService} após remover a conta,
     * para garantir que o ID de sessão anterior não continue válido.
     *
     * @param login login do usuário cujas sessões devem ser invalidadas.
     */
    public void invalidarSessoesDe(String login) {
        Iterator<Map.Entry<String, Sessao>> it = sessoes.entrySet().iterator();
        while (it.hasNext())
            if (it.next().getValue().getUsuario().getLogin().equals(login)) it.remove();
    }

    /** Invalida todas as sessões ativas. Chamado por {@code zerarSistema}. */
    public void limpar() { sessoes.clear(); }
}
