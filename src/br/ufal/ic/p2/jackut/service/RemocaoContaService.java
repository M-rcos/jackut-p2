package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException;
import br.ufal.ic.p2.jackut.model.Comunidade;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.*;

import java.util.List;

/**
 * Serviço responsável pela remoção completa da conta de um usuário.
 *
 * <p>A remoção de conta é uma operação transversal que envolve todos
 * os repositórios do sistema. Foi isolada em um serviço próprio para
 * não sobrecarregar nenhum dos serviços já existentes com dependências
 * desnecessárias para as demais operações.</p>
 *
 * <p>Ao remover um usuário, o sistema executa os passos abaixo
 * nesta ordem:</p>
 * <ol>
 *   <li>Valida a sessão do usuário a ser removido;</li>
 *   <li>Remove todas as comunidades criadas por ele (e atualiza as
 *       listas dos demais membros);</li>
 *   <li>Remove o usuário das listas de membros das demais comunidades;</li>
 *   <li>Remove o usuário das listas de amigos e convites de outros usuários;</li>
 *   <li>Remove todos os recados enviados por ou destinados a ele;</li>
 *   <li>Remove todas as mensagens destinadas a ele;</li>
 *   <li>Remove todos os relacionamentos que o envolvem;</li>
 *   <li>Remove o usuário do repositório;</li>
 *   <li>Invalida todas as suas sessões ativas.</li>
 * </ol>
 */
public class RemocaoContaService {

    private final SessaoService             sessaoService;
    private final UsuarioRepositorio        usuarioRepositorio;
    private final ComunidadeRepositorio     comunidadeRepositorio;
    private final RecadoRepositorio         recadoRepositorio;
    private final MensagemRepositorio       mensagemRepositorio;
    private final RelacionamentoRepositorio relacionamentoRepositorio;

    /**
     * @param sessaoService             serviço de sessões (validação e invalidação).
     * @param usuarioRepositorio        repositório de usuários.
     * @param comunidadeRepositorio     repositório de comunidades.
     * @param recadoRepositorio         repositório de recados.
     * @param mensagemRepositorio       repositório de mensagens.
     * @param relacionamentoRepositorio repositório de relacionamentos.
     */
    public RemocaoContaService(SessaoService sessaoService,
                               UsuarioRepositorio usuarioRepositorio,
                               ComunidadeRepositorio comunidadeRepositorio,
                               RecadoRepositorio recadoRepositorio,
                               MensagemRepositorio mensagemRepositorio,
                               RelacionamentoRepositorio relacionamentoRepositorio) {
        this.sessaoService             = sessaoService;
        this.usuarioRepositorio        = usuarioRepositorio;
        this.comunidadeRepositorio     = comunidadeRepositorio;
        this.recadoRepositorio         = recadoRepositorio;
        this.mensagemRepositorio       = mensagemRepositorio;
        this.relacionamentoRepositorio = relacionamentoRepositorio;
    }

    /**
     * Remove completamente a conta do usuário autenticado na sessão.
     *
     * @param sessaoId ID da sessão do usuário a remover.
     * @throws UsuarioNaoCadastradoException se a sessão não existir ou já tiver sido invalidada.
     */
    public void removerUsuario(String sessaoId) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        String login = usuario.getLogin();

        // Passo 1: comunidades criadas pelo usuário
        List<Comunidade> comunidadesDoDono = comunidadeRepositorio.listarPorDono(login);
        for (Comunidade c : comunidadesDoDono) {
            for (String membro : c.getMembros()) {
                if (!membro.equals(login)) {
                    Usuario membroUsuario = usuarioRepositorio.buscarPorLogin(membro);
                    if (membroUsuario != null) membroUsuario.removerComunidade(c.getNome());
                }
            }
            comunidadeRepositorio.remover(c);
        }

        // Passo 2: participações em outras comunidades
        for (Comunidade c : comunidadeRepositorio.listarTodas())
            if (c.ehMembro(login)) c.removerMembro(login);

        // Passo 3: listas de amigos e convites de outros usuários
        for (Usuario u : usuarioRepositorio.listarTodos()) {
            if (!u.getLogin().equals(login)) {
                u.removerAmigo(login);
                u.removerConviteEnviado(login);
                u.removerComunidade(login); // no-op se não contiver
            }
        }

        // Passos 4 e 5: recados, mensagens e relacionamentos
        recadoRepositorio.removerPorUsuario(login);
        mensagemRepositorio.removerPorUsuario(login);
        relacionamentoRepositorio.removerPorUsuario(login);

        // Passo 6: remoção do usuário e invalidação de sessão
        usuarioRepositorio.remover(usuario);
        sessaoService.invalidarSessoesDe(login);
    }
}
