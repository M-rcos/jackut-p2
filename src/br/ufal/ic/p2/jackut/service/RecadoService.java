package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.NaoHaRecadosException;
import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException;
import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoPodeEnviarRecadoParaSiMesmoException;
import br.ufal.ic.p2.jackut.model.Recado;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.RecadoRepositorio;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

/**
 * Serviço responsável pelo envio e leitura de recados entre usuários.
 *
 * <p>Recados são mensagens privadas FIFO: o primeiro a ser enviado é
 * o primeiro a ser lido. Cada leitura consome o recado da fila.</p>
 *
 * <p>Antes de enviar, verifica se o destinatário declarou o remetente
 * como inimigo, delegando ao {@link RelacionamentoService}. Resolve
 * o remetente a partir do ID de sessão internamente.</p>
 */
public class RecadoService {

    private final RecadoRepositorio     recadoRepositorio;
    private final UsuarioRepositorio    usuarioRepositorio;
    private final SessaoService         sessaoService;
    private final RelacionamentoService relacionamentoService;

    /**
     * @param recadoRepositorio     repositório de recados.
     * @param usuarioRepositorio    repositório de usuários (para validar destinatário).
     * @param sessaoService         serviço de sessões para resolver o remetente.
     * @param relacionamentoService serviço de relacionamentos para verificar bloqueio.
     */
    public RecadoService(RecadoRepositorio recadoRepositorio,
                         UsuarioRepositorio usuarioRepositorio,
                         SessaoService sessaoService,
                         RelacionamentoService relacionamentoService) {
        this.recadoRepositorio     = recadoRepositorio;
        this.usuarioRepositorio    = usuarioRepositorio;
        this.sessaoService         = sessaoService;
        this.relacionamentoService = relacionamentoService;
    }

    /**
     * Envia um recado do remetente autenticado para o destinatário.
     *
     * @param sessaoId           ID da sessão do remetente.
     * @param loginDestinatario  login de quem deve receber o recado.
     * @param texto              conteúdo do recado.
     * @throws UsuarioNaoPodeEnviarRecadoParaSiMesmoException se remetente == destinatário.
     * @throws UsuarioNaoCadastradoException                  se o destinatário não existir.
     * @throws br.ufal.ic.p2.jackut.exceptions.FuncaoInvalidaException
     *         se o destinatário declarou o remetente como inimigo.
     */
    public void enviarRecado(String sessaoId, String loginDestinatario, String texto) {
        Usuario remetente = sessaoService.getUsuarioDaSessao(sessaoId);

        if (remetente.getLogin().equals(loginDestinatario))
            throw new UsuarioNaoPodeEnviarRecadoParaSiMesmoException();

        if (usuarioRepositorio.buscarPorLogin(loginDestinatario) == null)
            throw new UsuarioNaoCadastradoException();

        relacionamentoService.verificarBloqueioInimigo(remetente.getLogin(), loginDestinatario);

        recadoRepositorio.adicionar(new Recado(remetente.getLogin(), loginDestinatario, texto));
    }

    /**
     * Lê e remove o próximo recado do usuário autenticado na sessão.
     *
     * @param  sessaoId ID da sessão do destinatário.
     * @return texto do próximo recado.
     * @throws NaoHaRecadosException se a fila de recados estiver vazia.
     */
    public String lerRecado(String sessaoId) {
        Usuario destinatario = sessaoService.getUsuarioDaSessao(sessaoId);
        Recado recado = recadoRepositorio.lerProximo(destinatario.getLogin());
        if (recado == null) throw new NaoHaRecadosException();
        return recado.getTexto();
    }

    /** Persiste todos os recados no arquivo JSON. */
    public void salvar() { recadoRepositorio.salvar(); }

    /** Apaga todos os recados do cache e do arquivo JSON. */
    public void limpar() { recadoRepositorio.limpar(); }
}
