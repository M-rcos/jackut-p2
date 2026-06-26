package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.Comunidade;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.ComunidadeRepositorio;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

import java.util.List;

/**
 * Serviço responsável pela criação, entrada e consulta de comunidades.
 *
 * <p>A associação de um usuário a uma comunidade é mantida em dois
 * lugares sincronizados: a lista de membros na {@link Comunidade}
 * (usada por {@code getMembrosComunidade}) e a lista de comunidades
 * no próprio {@link Usuario} (usada por {@code getComunidades}, pois
 * preserva a ordem de associação específica daquele usuário). O mesmo
 * padrão de espelhamento já é adotado para amizades.</p>
 *
 * <p>Resolve o usuário autenticado a partir do ID de sessão
 * internamente, em vez de recebê-lo pronto da {@code Facade}.</p>
 */
public class ComunidadeService {

    private final ComunidadeRepositorio comunidadeRepositorio;
    private final UsuarioRepositorio    usuarioRepositorio;
    private final SessaoService         sessaoService;

    /**
     * @param comunidadeRepositorio repositório de comunidades.
     * @param usuarioRepositorio    repositório de usuários.
     * @param sessaoService         serviço de sessões para resolver o usuário autenticado.
     */
    public ComunidadeService(ComunidadeRepositorio comunidadeRepositorio,
                             UsuarioRepositorio usuarioRepositorio,
                             SessaoService sessaoService) {
        this.comunidadeRepositorio = comunidadeRepositorio;
        this.usuarioRepositorio    = usuarioRepositorio;
        this.sessaoService         = sessaoService;
    }

    /**
     * Cria uma nova comunidade com o usuário autenticado como dono e
     * primeiro membro.
     *
     * @param sessaoId  ID da sessão do usuário criador.
     * @param nome      nome único da comunidade.
     * @param descricao descrição da comunidade.
     * @throws UsuarioNaoCadastradoException  se a sessão for inválida.
     * @throws ComunidadeJaExisteException    se já existir comunidade com este nome.
     */
    public void criarComunidade(String sessaoId, String nome, String descricao) {
        Usuario dono = sessaoService.getUsuarioDaSessao(sessaoId);
        if (comunidadeRepositorio.buscarPorNome(nome) != null)
            throw new ComunidadeJaExisteException();
        comunidadeRepositorio.adicionar(new Comunidade(nome, descricao, dono.getLogin()));
        dono.adicionarComunidade(nome);
    }

    /**
     * Adiciona o usuário autenticado como membro de uma comunidade existente.
     *
     * @param sessaoId ID da sessão do usuário.
     * @param nome     nome da comunidade.
     * @throws UsuarioNaoCadastradoException      se a sessão for inválida.
     * @throws ComunidadeNaoExisteException       se a comunidade não existir.
     * @throws UsuarioJaMembroComunidadeException se o usuário já for membro.
     */
    public void adicionarComunidade(String sessaoId, String nome) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        Comunidade comunidade = buscarOuErro(nome);
        if (comunidade.ehMembro(usuario.getLogin()))
            throw new UsuarioJaMembroComunidadeException();
        comunidade.adicionarMembro(usuario.getLogin());
        usuario.adicionarComunidade(nome);
    }

    /**
     * Retorna a descrição de uma comunidade.
     *
     * @param  nome nome da comunidade.
     * @return descrição da comunidade.
     * @throws ComunidadeNaoExisteException se a comunidade não existir.
     */
    public String getDescricaoComunidade(String nome) { return buscarOuErro(nome).getDescricao(); }

    /**
     * Retorna o login do dono de uma comunidade.
     *
     * @param  nome nome da comunidade.
     * @return login do dono.
     * @throws ComunidadeNaoExisteException se a comunidade não existir.
     */
    public String getDonoComunidade(String nome) { return buscarOuErro(nome).getDono(); }

    /**
     * Retorna os membros de uma comunidade no formato {@code {login1,login2}}.
     *
     * @param  nome nome da comunidade.
     * @return membros formatados.
     * @throws ComunidadeNaoExisteException se a comunidade não existir.
     */
    public String getMembrosComunidade(String nome) {
        List<String> membros = buscarOuErro(nome).getMembros();
        return "{" + String.join(",", membros) + "}";
    }

    /**
     * Retorna as comunidades do usuário identificado por login no formato
     * {@code {nome1,nome2}}, na ordem em que ele se associou.
     *
     * @param  login login do usuário.
     * @return comunidades do usuário formatadas.
     * @throws UsuarioNaoCadastradoException se o login não existir.
     */
    public String getComunidades(String login) {
        Usuario usuario = usuarioRepositorio.buscarPorLogin(login);
        if (usuario == null) throw new UsuarioNaoCadastradoException();
        List<String> comunidades = usuario.getComunidades();
        return "{" + String.join(",", comunidades) + "}";
    }

    private Comunidade buscarOuErro(String nome) {
        Comunidade c = comunidadeRepositorio.buscarPorNome(nome);
        if (c == null) throw new ComunidadeNaoExisteException();
        return c;
    }

    /** Persiste todas as comunidades no arquivo JSON. */
    public void salvar() { comunidadeRepositorio.salvar(); }

    /** Apaga todas as comunidades do cache e do arquivo JSON. */
    public void limpar() { comunidadeRepositorio.limpar(); }
}
