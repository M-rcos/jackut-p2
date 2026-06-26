package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

import java.util.List;

/**
 * Serviço responsável pela lógica de amizades no Jackut.
 *
 * <p>Gerencia o envio de convites e a confirmação de amizades.
 * Uma amizade só é estabelecida quando ambos os usuários se adicionam
 * mutuamente (convite cruzado). Antes de processar qualquer adição,
 * verifica se o alvo declarou o solicitante como inimigo, delegando
 * esta verificação ao {@link RelacionamentoService}.</p>
 *
 * <p>Resolve o usuário solicitante internamente a partir do ID de sessão,
 * em vez de recebê-lo pronto da {@code Facade}.</p>
 */
public class AmizadeService {

    private final UsuarioRepositorio    repositorio;
    private final SessaoService         sessaoService;
    private final RelacionamentoService relacionamentoService;

    /**
     * @param repositorio           repositório de usuários.
     * @param sessaoService         serviço de sessões para resolver o solicitante.
     * @param relacionamentoService serviço de relacionamentos para verificar bloqueio por inimizade.
     */
    public AmizadeService(UsuarioRepositorio repositorio,
                          SessaoService sessaoService,
                          RelacionamentoService relacionamentoService) {
        this.repositorio           = repositorio;
        this.sessaoService         = sessaoService;
        this.relacionamentoService = relacionamentoService;
    }

    /**
     * Adiciona um amigo ou envia um convite de amizade.
     *
     * <p>Se o alvo já tiver enviado um convite para o solicitante, a
     * amizade é confirmada imediatamente para ambos os lados.</p>
     *
     * <p>Ordem de validação: si mesmo ? não cadastrado ? bloqueio por
     * inimizade ? já amigo ? convite já enviado.</p>
     *
     * @param sessaoId   ID da sessão do solicitante.
     * @param loginAmigo login do usuário a adicionar.
     * @throws UsuarioNaoPodeAdicionarASiMesmoException se tentar adicionar a si mesmo.
     * @throws UsuarioNaoCadastradoException            se o alvo não existir.
     * @throws FuncaoInvalidaException                  se o alvo declarou o solicitante como inimigo.
     * @throws UsuarioJaAmigoException                  se já forem amigos confirmados.
     * @throws UsuarioJaAmigoAguardandoException        se o convite já foi enviado e aguarda aceitação.
     */
    public void adicionarAmigo(String sessaoId, String loginAmigo) {
        Usuario solicitante = sessaoService.getUsuarioDaSessao(sessaoId);

        if (solicitante.getLogin().equals(loginAmigo))
            throw new UsuarioNaoPodeAdicionarASiMesmoException();

        Usuario alvo = repositorio.buscarPorLogin(loginAmigo);
        if (alvo == null) throw new UsuarioNaoCadastradoException();

        relacionamentoService.verificarBloqueioInimigo(solicitante.getLogin(), loginAmigo);

        if (solicitante.ehAmigo(loginAmigo)) throw new UsuarioJaAmigoException();
        if (solicitante.enviouConvitePara(loginAmigo)) throw new UsuarioJaAmigoAguardandoException();

        if (alvo.enviouConvitePara(solicitante.getLogin())) {
            solicitante.adicionarAmigo(loginAmigo);
            alvo.adicionarAmigo(solicitante.getLogin());
            alvo.removerConviteEnviado(solicitante.getLogin());
        } else {
            solicitante.adicionarConviteEnviado(loginAmigo);
        }
    }

    /**
     * Verifica se dois usuários são amigos confirmados.
     * Não exige sessão ativa ? é uma consulta pública.
     *
     * @param  login      login do primeiro usuário.
     * @param  loginAmigo login do segundo usuário.
     * @return {@code true} se forem amigos confirmados.
     */
    public boolean ehAmigo(String login, String loginAmigo) {
        Usuario u = repositorio.buscarPorLogin(login);
        return u != null && u.ehAmigo(loginAmigo);
    }

    /**
     * Retorna a lista de amigos do usuário no formato {@code {login1,login2}}.
     * Não exige sessão ativa ? é uma consulta pública.
     *
     * @param  login login do usuário.
     * @return lista de amigos formatada.
     * @throws UsuarioNaoCadastradoException se o login não existir.
     */
    public String getAmigos(String login) {
        Usuario u = repositorio.buscarPorLogin(login);
        if (u == null) throw new UsuarioNaoCadastradoException();
        List<String> amigos = u.getAmigos();
        return amigos.isEmpty() ? "{}" : "{" + String.join(",", amigos) + "}";
    }
}
