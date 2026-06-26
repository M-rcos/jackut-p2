package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.ComunidadeNaoExisteException;
import br.ufal.ic.p2.jackut.exceptions.NaoHaMensagensException;
import br.ufal.ic.p2.jackut.model.Comunidade;
import br.ufal.ic.p2.jackut.model.Mensagem;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.ComunidadeRepositorio;
import br.ufal.ic.p2.jackut.persistence.MensagemRepositorio;

/**
 * Serviço responsável pelo envio e leitura de mensagens de comunidade.
 *
 * <p>O envio aplica <em>fan-out</em>: uma cópia da mensagem é enfileirada
 * para cada membro da comunidade no momento do envio. Cada membro lê
 * sua própria cópia de forma independente, sem interferir nos demais.
 * O mecanismo é idêntico ao de recados, mas em escala de comunidade.</p>
 *
 * <p>A ordem de validação em {@link #enviarMensagem} é: sessão antes de
 * comunidade. Assim, um ID de sessão inválido lança
 * {@code UsuarioNaoCadastradoException} antes de verificar se a
 * comunidade existe, mantendo consistência com os demais serviços.</p>
 *
 * <p>Mensagens e recados usam filas separadas com erros distintos
 * ({@code "Não há mensagens."} vs {@code "Não há recados."}), conforme
 * especificado no enunciado da US7.</p>
 */
public class MensagemService {

    private final MensagemRepositorio   mensagemRepositorio;
    private final ComunidadeRepositorio comunidadeRepositorio;
    private final SessaoService         sessaoService;

    /**
     * @param mensagemRepositorio   repositório de mensagens.
     * @param comunidadeRepositorio repositório de comunidades (para obter membros).
     * @param sessaoService         serviço de sessões para resolver o remetente.
     */
    public MensagemService(MensagemRepositorio mensagemRepositorio,
                           ComunidadeRepositorio comunidadeRepositorio,
                           SessaoService sessaoService) {
        this.mensagemRepositorio   = mensagemRepositorio;
        this.comunidadeRepositorio = comunidadeRepositorio;
        this.sessaoService         = sessaoService;
    }

    /**
     * Envia uma mensagem para todos os membros da comunidade (fan-out).
     *
     * @param sessaoId       ID da sessão do remetente.
     * @param nomeComunidade nome da comunidade destinatária.
     * @param texto          conteúdo da mensagem.
     * @throws br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException
     *         se a sessão não existir ou for inválida.
     * @throws ComunidadeNaoExisteException se a comunidade não existir.
     */
    public void enviarMensagem(String sessaoId, String nomeComunidade, String texto) {
        sessaoService.getUsuarioDaSessao(sessaoId); // valida sessão

        Comunidade comunidade = comunidadeRepositorio.buscarPorNome(nomeComunidade);
        if (comunidade == null) throw new ComunidadeNaoExisteException();

        for (String membro : comunidade.getMembros())
            mensagemRepositorio.adicionar(new Mensagem(nomeComunidade, membro, texto));
    }

    /**
     * Lê e remove a próxima mensagem do usuário autenticado na sessão.
     *
     * @param  sessaoId ID da sessão do destinatário.
     * @return texto da próxima mensagem.
     * @throws NaoHaMensagensException se a fila de mensagens estiver vazia.
     */
    public String lerMensagem(String sessaoId) {
        Usuario destinatario = sessaoService.getUsuarioDaSessao(sessaoId);
        Mensagem mensagem = mensagemRepositorio.lerProximo(destinatario.getLogin());
        if (mensagem == null) throw new NaoHaMensagensException();
        return mensagem.getTexto();
    }

    /** Persiste todas as mensagens no arquivo JSON. */
    public void salvar() { mensagemRepositorio.salvar(); }

    /** Apaga todas as mensagens do cache e do arquivo JSON. */
    public void limpar() { mensagemRepositorio.limpar(); }
}
