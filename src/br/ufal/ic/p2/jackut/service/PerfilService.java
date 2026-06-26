package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.model.Usuario;

/**
 * Serviço responsável pela edição de perfil de um usuário autenticado.
 *
 * <p>Foi extraído de {@code UsuarioService} para resolver a sessão
 * internamente antes de editar o perfil. Antes desta extração, a
 * {@code Facade} buscava o {@link Usuario} via {@code SessaoService}
 * e o repassava ao {@code UsuarioService} ? uma coordenação de domínio
 * que não pertencia à Facade. Agora a Facade apenas repassa o ID de
 * sessão como {@code String} e este serviço cuida do restante.</p>
 */
public class PerfilService {

    private final SessaoService  sessaoService;
    private final UsuarioService usuarioService;

    /**
     * @param sessaoService  serviço de sessões para resolver o usuário autenticado.
     * @param usuarioService serviço de usuários para aplicar a edição de perfil.
     */
    public PerfilService(SessaoService sessaoService, UsuarioService usuarioService) {
        this.sessaoService  = sessaoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Edita um atributo do perfil do usuário autenticado na sessão informada.
     *
     * @param sessaoId ID da sessão ativa do usuário.
     * @param atributo nome do atributo a definir ou atualizar.
     * @param valor    novo valor do atributo.
     * @throws br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException
     *         se a sessão não existir ou for inválida.
     */
    public void editarPerfil(String sessaoId, String atributo, String valor) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        usuarioService.editarPerfil(usuario, atributo, valor);
    }
}
