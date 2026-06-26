package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.*;
import br.ufal.ic.p2.jackut.persistence.RecadoRepositorio;
import br.ufal.ic.p2.jackut.persistence.RelacionamentoRepositorio;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

import java.util.ArrayList;
import java.util.List;

/**
 * Serviço responsável pelos três tipos de relacionamento do Jackut:
 * fã-ídolo, paquera e inimizade.
 *
 * <p>Centraliza as três funcionalidades porque compartilham o mesmo
 * repositório ({@link RelacionamentoRepositorio}) e as mesmas validações
 * básicas (si mesmo, não cadastrado, bloqueio por inimigo). A diferenciação
 * de comportamento é realizada pelos subtipos de {@link Relacionamento},
 * sem uso de {@code instanceof} em nenhum ponto.</p>
 *
 * <p>O método {@link #verificarBloqueioInimigo(String, String)} é exposto
 * publicamente para ser chamado por {@link AmizadeService} e
 * {@link RecadoService}, evitando duplicação da lógica de consulta ao
 * repositório.</p>
 */
public class RelacionamentoService {

    private final RelacionamentoRepositorio relacionamentoRepositorio;
    private final UsuarioRepositorio        usuarioRepositorio;
    private final RecadoRepositorio         recadoRepositorio;
    private final SessaoService             sessaoService;

    /**
     * @param relacionamentoRepositorio repositório de relacionamentos.
     * @param usuarioRepositorio        repositório de usuários (para buscar nomes e validar logins).
     * @param recadoRepositorio         repositório de recados (para enviar recados de paquera mútua).
     * @param sessaoService             serviço de sessões para resolver o usuário autenticado.
     */
    public RelacionamentoService(RelacionamentoRepositorio relacionamentoRepositorio,
                                 UsuarioRepositorio usuarioRepositorio,
                                 RecadoRepositorio recadoRepositorio,
                                 SessaoService sessaoService) {
        this.relacionamentoRepositorio = relacionamentoRepositorio;
        this.usuarioRepositorio        = usuarioRepositorio;
        this.recadoRepositorio         = recadoRepositorio;
        this.sessaoService             = sessaoService;
    }

    // -------------------------------------------------------------------------
    // Fã-ídolo
    // -------------------------------------------------------------------------

    /**
     * Adiciona um ídolo para o usuário autenticado, tornando-o fã do ídolo.
     *
     * <p>Ordem de validação: si mesmo ? não cadastrado ? bloqueio por
     * inimizade ? já é ídolo.</p>
     *
     * @param sessaoId   ID da sessão do fã.
     * @param loginIdolo login do usuário a ser declarado ídolo.
     * @throws UsuarioNaoPodeSerFaDeSiMesmoException se tentar declarar a si mesmo como ídolo.
     * @throws UsuarioNaoCadastradoException         se o ídolo não existir.
     * @throws FuncaoInvalidaException               se o ídolo declarou o fã como inimigo.
     * @throws UsuarioJaAdicionadoComoIdoloException se o relacionamento já existir.
     */
    public void adicionarIdolo(String sessaoId, String loginIdolo) {
        Usuario fa = sessaoService.getUsuarioDaSessao(sessaoId);

        if (fa.getLogin().equals(loginIdolo))
            throw new UsuarioNaoPodeSerFaDeSiMesmoException();
        if (usuarioRepositorio.buscarPorLogin(loginIdolo) == null)
            throw new UsuarioNaoCadastradoException();

        verificarBloqueioInimigo(fa.getLogin(), loginIdolo);

        if (relacionamentoRepositorio.existe(RelacaoFa.TIPO, fa.getLogin(), loginIdolo))
            throw new UsuarioJaAdicionadoComoIdoloException();

        relacionamentoRepositorio.adicionar(new RelacaoFa(fa.getLogin(), loginIdolo));
    }

    /**
     * Verifica se {@code loginFa} é fã de {@code loginIdolo}.
     * Consulta pública, não exige sessão.
     *
     * @param  loginFa    login do suposto fã.
     * @param  loginIdolo login do suposto ídolo.
     * @return {@code true} se o relacionamento fã-ídolo existir.
     */
    public boolean ehFa(String loginFa, String loginIdolo) {
        return relacionamentoRepositorio.existe(RelacaoFa.TIPO, loginFa, loginIdolo);
    }

    /**
     * Retorna os fãs do usuário informado no formato {@code {login1,login2}}.
     * Consulta pública, não exige sessão.
     *
     * @param  login login do ídolo.
     * @return fãs formatados, ou {@code {}} se não houver.
     */
    public String getFas(String login) {
        List<String> fas = new ArrayList<>();
        for (Relacionamento r : relacionamentoRepositorio.listarPorTipoEDestino(RelacaoFa.TIPO, login))
            fas.add(r.getOrigem());
        return fas.isEmpty() ? "{}" : "{" + String.join(",", fas) + "}";
    }

    // -------------------------------------------------------------------------
    // Paquera
    // -------------------------------------------------------------------------

    /**
     * Declara uma paquera para o usuário autenticado.
     * Se a paquera for mútua, envia recados automáticos a ambos.
     *
     * <p>Ordem de validação: si mesmo ? não cadastrado ? bloqueio por
     * inimizade ? já é paquera.</p>
     *
     * @param sessaoId      ID da sessão de quem declara a paquera.
     * @param loginPaquera  login da paquera.
     * @throws UsuarioNaoPodeSerPaqueraDeSiMesmoException se tentar declarar a si mesmo.
     * @throws UsuarioNaoCadastradoException              se a paquera não existir.
     * @throws FuncaoInvalidaException                    se a paquera declarou o usuário como inimigo.
     * @throws UsuarioJaAdicionadoComoPaqueraException    se o relacionamento já existir.
     */
    public void adicionarPaquera(String sessaoId, String loginPaquera) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);

        if (usuario.getLogin().equals(loginPaquera))
            throw new UsuarioNaoPodeSerPaqueraDeSiMesmoException();

        Usuario alvo = usuarioRepositorio.buscarPorLogin(loginPaquera);
        if (alvo == null) throw new UsuarioNaoCadastradoException();

        verificarBloqueioInimigo(usuario.getLogin(), loginPaquera);

        if (relacionamentoRepositorio.existe(RelacaoPaquera.TIPO, usuario.getLogin(), loginPaquera))
            throw new UsuarioJaAdicionadoComoPaqueraException();

        relacionamentoRepositorio.adicionar(new RelacaoPaquera(usuario.getLogin(), loginPaquera));

        // Paquera mútua: envia recado automático a ambos
        if (relacionamentoRepositorio.existe(RelacaoPaquera.TIPO, loginPaquera, usuario.getLogin())) {
            recadoRepositorio.adicionar(new Recado(
                "Jackut", usuario.getLogin(),
                alvo.getNome() + " é seu paquera - Recado do Jackut."));
            recadoRepositorio.adicionar(new Recado(
                "Jackut", loginPaquera,
                usuario.getNome() + " é seu paquera - Recado do Jackut."));
        }
    }

    /**
     * Verifica se o usuário autenticado na sessão tem o login informado
     * como paquera. Consulta privada ? exige sessão ativa.
     *
     * @param  sessaoId    ID da sessão do usuário consultante.
     * @param  loginPaquera login a verificar.
     * @return {@code true} se o relacionamento de paquera existir.
     */
    public boolean ehPaquera(String sessaoId, String loginPaquera) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        return relacionamentoRepositorio.existe(RelacaoPaquera.TIPO, usuario.getLogin(), loginPaquera);
    }

    /**
     * Retorna as paqueras do usuário autenticado no formato {@code {login1,login2}}.
     * Consulta privada ? exige sessão ativa.
     *
     * @param  sessaoId ID da sessão do usuário.
     * @return paqueras formatadas, ou {@code {}} se não houver.
     */
    public String getPaqueras(String sessaoId) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);
        List<String> paqueras = new ArrayList<>();
        for (Relacionamento r : relacionamentoRepositorio
                .listarPorTipoEOrigem(RelacaoPaquera.TIPO, usuario.getLogin()))
            paqueras.add(r.getDestino());
        return paqueras.isEmpty() ? "{}" : "{" + String.join(",", paqueras) + "}";
    }

    // -------------------------------------------------------------------------
    // Inimizade
    // -------------------------------------------------------------------------

    /**
     * Declara um inimigo para o usuário autenticado.
     *
     * @param sessaoId      ID da sessão de quem declara a inimizade.
     * @param loginInimigo  login de quem será declarado inimigo.
     * @throws UsuarioNaoPodeSerInimigoDeSiMesmoException se tentar declarar a si mesmo.
     * @throws UsuarioNaoCadastradoException              se o inimigo não existir.
     * @throws UsuarioJaAdicionadoComoInimigoException    se o relacionamento já existir.
     */
    public void adicionarInimigo(String sessaoId, String loginInimigo) {
        Usuario usuario = sessaoService.getUsuarioDaSessao(sessaoId);

        if (usuario.getLogin().equals(loginInimigo))
            throw new UsuarioNaoPodeSerInimigoDeSiMesmoException();
        if (usuarioRepositorio.buscarPorLogin(loginInimigo) == null)
            throw new UsuarioNaoCadastradoException();
        if (relacionamentoRepositorio.existe(RelacaoInimigo.TIPO, usuario.getLogin(), loginInimigo))
            throw new UsuarioJaAdicionadoComoInimigoException();

        relacionamentoRepositorio.adicionar(new RelacaoInimigo(usuario.getLogin(), loginInimigo));
    }

    // -------------------------------------------------------------------------
    // Bloqueio por inimizade ? usado por outros serviços
    // -------------------------------------------------------------------------

    /**
     * Verifica se {@code loginAlvo} declarou {@code loginSolicitante} como
     * inimigo e, em caso positivo, lança {@link FuncaoInvalidaException}
     * com o nome do alvo.
     *
     * <p>Chamado por {@link AmizadeService}, {@link RecadoService} e
     * internamente por {@link #adicionarIdolo} e {@link #adicionarPaquera}
     * para bloquear interações quando o alvo declarou o solicitante como
     * inimigo. Centralizar aqui evita duplicação da lógica de consulta.</p>
     *
     * @param loginSolicitante login de quem tenta realizar a ação.
     * @param loginAlvo        login de quem pode ter declarado inimizade.
     * @throws FuncaoInvalidaException se {@code loginAlvo} declarou
     *         {@code loginSolicitante} como inimigo.
     */
    public void verificarBloqueioInimigo(String loginSolicitante, String loginAlvo) {
        if (relacionamentoRepositorio.existe(RelacaoInimigo.TIPO, loginAlvo, loginSolicitante)) {
            Usuario alvo = usuarioRepositorio.buscarPorLogin(loginAlvo);
            throw new FuncaoInvalidaException(alvo.getNome());
        }
    }

    /** Persiste todos os relacionamentos no arquivo JSON. */
    public void salvar() { relacionamentoRepositorio.salvar(); }

    /** Apaga todos os relacionamentos do cache e do arquivo JSON. */
    public void limpar() { relacionamentoRepositorio.limpar(); }
}
