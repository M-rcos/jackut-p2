package br.ufal.ic.p2.jackut;

import br.ufal.ic.p2.jackut.persistence.*;
import br.ufal.ic.p2.jackut.service.*;

/**
 * Fachada do sistema Jackut.
 *
 * <p>Único ponto de entrada exposto ao framework EasyAccept.
 * Aplica o padrão <strong>Facade</strong>: cada método público
 * corresponde a exatamente um comando de teste e faz uma única
 * chamada ao serviço responsável, sem nenhuma lógica de domínio,
 * resolução de sessão ou manipulação de objetos de modelo.</p>
 *
 * <p>A montagem do grafo de dependências (repositórios e serviços)
 * ocorre no método privado {@link #inicializar()}, chamado no
 * construtor e também por {@link #zerarSistema()} para reiniciar
 * o estado em memória.</p>
 */
public class Facade {

    private UsuarioRepositorio        usuarioRepositorio;
    private RecadoRepositorio         recadoRepositorio;
    private ComunidadeRepositorio     comunidadeRepositorio;
    private MensagemRepositorio       mensagemRepositorio;
    private RelacionamentoRepositorio relacionamentoRepositorio;

    private UsuarioService        usuarioService;
    private SessaoService         sessaoService;
    private PerfilService         perfilService;
    private AmizadeService        amizadeService;
    private RecadoService         recadoService;
    private ComunidadeService     comunidadeService;
    private MensagemService       mensagemService;
    private RelacionamentoService relacionamentoService;
    private RemocaoContaService   remocaoContaService;

    /** Inicializa o sistema carregando os dados persistidos. */
    public Facade() {
        inicializar();
    }

    /**
     * Monta o grafo completo de repositórios e serviços.
     * A ordem de criação respeita as dependências: repositórios ?
     * serviços base ({@code UsuarioService}, {@code SessaoService}) ?
     * serviços que dependem de sessão.
     */
    private void inicializar() {
        usuarioRepositorio        = new UsuarioRepositorio();
        recadoRepositorio         = new RecadoRepositorio();
        comunidadeRepositorio     = new ComunidadeRepositorio();
        mensagemRepositorio       = new MensagemRepositorio();
        relacionamentoRepositorio = new RelacionamentoRepositorio();

        usuarioService        = new UsuarioService(usuarioRepositorio);
        sessaoService         = new SessaoService(usuarioService);
        relacionamentoService = new RelacionamentoService(
                relacionamentoRepositorio, usuarioRepositorio,
                recadoRepositorio, sessaoService);
        perfilService         = new PerfilService(sessaoService, usuarioService);
        amizadeService        = new AmizadeService(
                usuarioRepositorio, sessaoService, relacionamentoService);
        recadoService         = new RecadoService(
                recadoRepositorio, usuarioRepositorio,
                sessaoService, relacionamentoService);
        comunidadeService     = new ComunidadeService(
                comunidadeRepositorio, usuarioRepositorio, sessaoService);
        mensagemService       = new MensagemService(
                mensagemRepositorio, comunidadeRepositorio, sessaoService);
        remocaoContaService   = new RemocaoContaService(
                sessaoService, usuarioRepositorio, comunidadeRepositorio,
                recadoRepositorio, mensagemRepositorio, relacionamentoRepositorio);
    }

    // -------------------------------------------------------------------------
    // Controle do sistema
    // -------------------------------------------------------------------------

    /**
     * Apaga todos os dados persistidos e reinicia o sistema do zero.
     * Equivalente a deletar todos os arquivos JSON e reinicializar
     * os repositórios com caches vazios.
     */
    public void zerarSistema() {
        usuarioService.limpar();
        recadoService.limpar();
        comunidadeService.limpar();
        mensagemService.limpar();
        relacionamentoService.limpar();
        sessaoService.limpar();
    }

    /**
     * Persiste todos os dados em arquivo e encerra o sistema.
     * Após este comando, os dados estarão disponíveis na próxima
     * execução sem necessidade de recriar nada.
     */
    public void encerrarSistema() {
        usuarioService.salvar();
        recadoService.salvar();
        comunidadeService.salvar();
        mensagemService.salvar();
        relacionamentoService.salvar();
    }

    // -------------------------------------------------------------------------
    // US1 ? Criação de conta
    // -------------------------------------------------------------------------

    /**
     * Cria um novo usuário com login, senha e nome.
     *
     * @param login login único do usuário.
     * @param senha senha de acesso.
     * @param nome  nome de exibição (pode ser vazio).
     */
    public void criarUsuario(String login, String senha, String nome) {
        usuarioService.criarUsuario(login, senha, nome);
    }

    /**
     * Autentica um usuário e abre uma sessão.
     *
     * @param  login login do usuário.
     * @param  senha senha do usuário.
     * @return ID único da sessão criada.
     */
    public String abrirSessao(String login, String senha) {
        return sessaoService.abrirSessao(login, senha);
    }

    /**
     * Retorna o valor de um atributo de um usuário identificado por login.
     *
     * @param  login    login do usuário.
     * @param  atributo nome do atributo desejado.
     * @return valor do atributo.
     */
    public String getAtributoUsuario(String login, String atributo) {
        return usuarioService.getAtributo(login, atributo);
    }

    // -------------------------------------------------------------------------
    // US2 ? Edição de perfil
    // -------------------------------------------------------------------------

    /**
     * Edita ou cria um atributo no perfil do usuário autenticado.
     *
     * @param sessaoId ID da sessão ativa.
     * @param atributo nome do atributo a definir.
     * @param valor    novo valor.
     */
    public void editarPerfil(String sessaoId, String atributo, String valor) {
        perfilService.editarPerfil(sessaoId, atributo, valor);
    }

    // -------------------------------------------------------------------------
    // US3 ? Amigos
    // -------------------------------------------------------------------------

    /**
     * Adiciona um amigo ou envia um convite de amizade.
     *
     * @param sessaoId   ID da sessão do solicitante.
     * @param loginAmigo login do usuário a adicionar.
     */
    public void adicionarAmigo(String sessaoId, String loginAmigo) {
        amizadeService.adicionarAmigo(sessaoId, loginAmigo);
    }

    /**
     * Verifica se dois usuários são amigos confirmados.
     *
     * @param  login      login do primeiro usuário.
     * @param  loginAmigo login do segundo usuário.
     * @return {@code true} se forem amigos confirmados.
     */
    public boolean ehAmigo(String login, String loginAmigo) {
        return amizadeService.ehAmigo(login, loginAmigo);
    }

    /**
     * Retorna a lista de amigos do usuário no formato {@code {login1,login2}}.
     *
     * @param  login login do usuário.
     * @return lista de amigos formatada.
     */
    public String getAmigos(String login) {
        return amizadeService.getAmigos(login);
    }

    // -------------------------------------------------------------------------
    // US4 ? Recados
    // -------------------------------------------------------------------------

    /**
     * Envia um recado privado para outro usuário.
     *
     * @param sessaoId    ID da sessão do remetente.
     * @param destinatario login do destinatário.
     * @param recado      conteúdo do recado.
     */
    public void enviarRecado(String sessaoId, String destinatario, String recado) {
        recadoService.enviarRecado(sessaoId, destinatario, recado);
    }

    /**
     * Lê e remove o próximo recado do usuário autenticado.
     *
     * @param  sessaoId ID da sessão do destinatário.
     * @return conteúdo do próximo recado.
     */
    public String lerRecado(String sessaoId) {
        return recadoService.lerRecado(sessaoId);
    }

    // -------------------------------------------------------------------------
    // US5 ? Criação de comunidades
    // -------------------------------------------------------------------------

    /**
     * Cria uma nova comunidade com o usuário autenticado como dono.
     *
     * @param sessaoId  ID da sessão do criador.
     * @param nome      nome único da comunidade.
     * @param descricao descrição da comunidade.
     */
    public void criarComunidade(String sessaoId, String nome, String descricao) {
        comunidadeService.criarComunidade(sessaoId, nome, descricao);
    }

    /**
     * @param  nome nome da comunidade.
     * @return descrição da comunidade.
     */
    public String getDescricaoComunidade(String nome) {
        return comunidadeService.getDescricaoComunidade(nome);
    }

    /**
     * @param  nome nome da comunidade.
     * @return login do dono da comunidade.
     */
    public String getDonoComunidade(String nome) {
        return comunidadeService.getDonoComunidade(nome);
    }

    /**
     * @param  nome nome da comunidade.
     * @return membros da comunidade no formato {@code {login1,login2}}.
     */
    public String getMembrosComunidade(String nome) {
        return comunidadeService.getMembrosComunidade(nome);
    }

    // -------------------------------------------------------------------------
    // US6 ? Adição de comunidades
    // -------------------------------------------------------------------------

    /**
     * Adiciona o usuário autenticado como membro de uma comunidade.
     *
     * @param sessaoId ID da sessão do usuário.
     * @param nome     nome da comunidade.
     */
    public void adicionarComunidade(String sessaoId, String nome) {
        comunidadeService.adicionarComunidade(sessaoId, nome);
    }

    /**
     * Retorna as comunidades do usuário no formato {@code {nome1,nome2}},
     * na ordem de associação.
     *
     * @param  login login do usuário.
     * @return comunidades formatadas.
     */
    public String getComunidades(String login) {
        return comunidadeService.getComunidades(login);
    }

    // -------------------------------------------------------------------------
    // US7 ? Mensagens de comunidade
    // -------------------------------------------------------------------------

    /**
     * Envia uma mensagem para todos os membros de uma comunidade.
     *
     * @param sessaoId   ID da sessão do remetente.
     * @param comunidade nome da comunidade destinatária.
     * @param mensagem   conteúdo da mensagem.
     */
    public void enviarMensagem(String sessaoId, String comunidade, String mensagem) {
        mensagemService.enviarMensagem(sessaoId, comunidade, mensagem);
    }

    /**
     * Lê e remove a próxima mensagem de comunidade do usuário autenticado.
     *
     * @param  sessaoId ID da sessão do destinatário.
     * @return conteúdo da próxima mensagem.
     */
    public String lerMensagem(String sessaoId) {
        return mensagemService.lerMensagem(sessaoId);
    }

    // -------------------------------------------------------------------------
    // US8 ? Relacionamentos: fã-ídolo, paquera, inimizade
    // -------------------------------------------------------------------------

    /**
     * Adiciona um ídolo para o usuário autenticado.
     *
     * @param sessaoId   ID da sessão do fã.
     * @param loginIdolo login do ídolo.
     */
    public void adicionarIdolo(String sessaoId, String loginIdolo) {
        relacionamentoService.adicionarIdolo(sessaoId, loginIdolo);
    }

    /**
     * Verifica se {@code loginFa} é fã de {@code loginIdolo}.
     *
     * @param  loginFa    login do suposto fã.
     * @param  loginIdolo login do suposto ídolo.
     * @return {@code true} se o relacionamento existir.
     */
    public boolean ehFa(String loginFa, String loginIdolo) {
        return relacionamentoService.ehFa(loginFa, loginIdolo);
    }

    /**
     * Retorna os fãs do usuário no formato {@code {login1,login2}}.
     *
     * @param  login login do ídolo.
     * @return fãs formatados.
     */
    public String getFas(String login) {
        return relacionamentoService.getFas(login);
    }

    /**
     * Declara uma paquera para o usuário autenticado.
     *
     * @param sessaoId     ID da sessão de quem declara.
     * @param loginPaquera login da paquera.
     */
    public void adicionarPaquera(String sessaoId, String loginPaquera) {
        relacionamentoService.adicionarPaquera(sessaoId, loginPaquera);
    }

    /**
     * Verifica se o usuário autenticado tem o login informado como paquera.
     * Consulta privada ? exige sessão ativa.
     *
     * @param  sessaoId    ID da sessão do usuário.
     * @param  loginPaquera login a verificar.
     * @return {@code true} se o relacionamento existir.
     */
    public boolean ehPaquera(String sessaoId, String loginPaquera) {
        return relacionamentoService.ehPaquera(sessaoId, loginPaquera);
    }

    /**
     * Retorna as paqueras do usuário autenticado no formato {@code {login1,login2}}.
     * Consulta privada ? exige sessão ativa.
     *
     * @param  sessaoId ID da sessão do usuário.
     * @return paqueras formatadas.
     */
    public String getPaqueras(String sessaoId) {
        return relacionamentoService.getPaqueras(sessaoId);
    }

    /**
     * Declara um inimigo para o usuário autenticado.
     *
     * @param sessaoId     ID da sessão de quem declara.
     * @param loginInimigo login de quem será declarado inimigo.
     */
    public void adicionarInimigo(String sessaoId, String loginInimigo) {
        relacionamentoService.adicionarInimigo(sessaoId, loginInimigo);
    }

    // -------------------------------------------------------------------------
    // US9 ? Remoção de conta
    // -------------------------------------------------------------------------

    /**
     * Remove completamente a conta do usuário autenticado na sessão.
     * Apaga perfil, comunidades criadas, participações, recados,
     * mensagens, relacionamentos e invalida a sessão.
     *
     * @param sessaoId ID da sessão do usuário a remover.
     */
    public void removerUsuario(String sessaoId) {
        remocaoContaService.removerUsuario(sessaoId);
    }
}
