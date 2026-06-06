package br.ufal.ic.p2.jackut;

import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.RecadoRepositorio;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;
import br.ufal.ic.p2.jackut.service.AmizadeService;
import br.ufal.ic.p2.jackut.service.RecadoService;
import br.ufal.ic.p2.jackut.service.SessaoService;
import br.ufal.ic.p2.jackut.service.UsuarioService;

/**
 * Fachada do sistema Jackut.
 * Ponto de entrada único para o EasyAccept; delega toda a lógica aos serviços.
 */
public class Facade {

    private UsuarioRepositorio usuarioRepositorio;
    private RecadoRepositorio  recadoRepositorio;
    private UsuarioService     usuarioService;
    private SessaoService      sessaoService;
    private AmizadeService     amizadeService;
    private RecadoService      recadoService;

    public Facade() {
        inicializar();
    }

    private void inicializar() {
        usuarioRepositorio = new UsuarioRepositorio();
        recadoRepositorio  = new RecadoRepositorio();
        usuarioService     = new UsuarioService(usuarioRepositorio);
        sessaoService      = new SessaoService(usuarioService);
        amizadeService     = new AmizadeService(usuarioRepositorio);
        recadoService      = new RecadoService(recadoRepositorio, usuarioRepositorio);
    }

    // -------------------------------------------------------------------------
    // Controle do sistema
    // -------------------------------------------------------------------------

    public void zerarSistema() {
        usuarioService.limpar();
        recadoService.limpar();
        sessaoService.limpar();
    }

    public void encerrarSistema() {
        usuarioService.salvar();
        recadoService.salvar();
    }

    // -------------------------------------------------------------------------
    // US1 — Criação de conta
    // -------------------------------------------------------------------------

    public void criarUsuario(String login, String senha, String nome) {
        usuarioService.criarUsuario(login, senha, nome);
    }

    public String abrirSessao(String login, String senha) {
        return sessaoService.abrirSessao(login, senha);
    }

    public String getAtributoUsuario(String login, String atributo) {
        return usuarioService.getAtributo(login, atributo);
    }

    // -------------------------------------------------------------------------
    // US2 — Edição de perfil
    // -------------------------------------------------------------------------

    public void editarPerfil(String sessaoId, String atributo, String valor) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        usuarioService.editarPerfil(usuario, atributo, valor);
    }

    // -------------------------------------------------------------------------
    // US3 — Amigos
    // -------------------------------------------------------------------------

    public void adicionarAmigo(String sessaoId, String loginAmigo) {
        Usuario solicitante = sessaoService.getUsuarioDaSessao(sessaoId);
        amizadeService.adicionarAmigo(solicitante, loginAmigo);
    }

    public boolean ehAmigo(String login, String loginAmigo) {
        return amizadeService.ehAmigo(login, loginAmigo);
    }

    public String getAmigos(String login) {
        return amizadeService.getAmigos(login);
    }

    // -------------------------------------------------------------------------
    // US4 — Recados
    // -------------------------------------------------------------------------

    public void enviarRecado(String sessaoId, String destinatario, String recado) {
        Usuario remetente = sessaoService.getUsuarioDaSessao(sessaoId);
        recadoService.enviarRecado(remetente, destinatario, recado);
    }

    public String lerRecado(String sessaoId) {
        Usuario destinatario = sessaoService.getUsuarioDaSessao(sessaoId);
        return recadoService.lerRecado(destinatario);
    }
}
