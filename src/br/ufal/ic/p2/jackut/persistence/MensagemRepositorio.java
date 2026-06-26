package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Mensagem;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de mensagens de comunidade.
 *
 * <p>Mantém uma fila global de mensagens em {@code data/mensagens.json},
 * uma entrada por membro destinatário. A leitura é destrutiva: ao ler,
 * a mensagem é removida da fila daquele membro.</p>
 *
 * <p>O fan-out (replicação por membro) é feito no envio pelo
 * {@code MensagemService}, não aqui: este repositório apenas armazena
 * e recupera as cópias individuais.</p>
 */
public class MensagemRepositorio extends Repositorio<Mensagem> {

    private static final String ARQUIVO = "data/mensagens.json";

    @Override
    protected String getCaminhoArquivo() { return ARQUIVO; }

    @Override
    protected Mensagem deserializar(Map<String, Object> dados) {
        return new Mensagem(
            JsonUtil.getString(dados, "comunidade"),
            JsonUtil.getString(dados, "destinatario"),
            JsonUtil.getString(dados, "texto")
        );
    }

    @Override
    protected Map<String, Object> serializar(Mensagem m) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("comunidade",   m.getComunidade());
        dados.put("destinatario", m.getDestinatario());
        dados.put("texto",        m.getTexto());
        return dados;
    }

    /**
     * Adiciona uma mensagem ao final da fila global.
     *
     * @param mensagem mensagem a enfileirar.
     */
    public void adicionar(Mensagem mensagem) { adicionarAoCache(mensagem); }

    /**
     * Retorna e remove a primeira mensagem destinada ao login informado.
     *
     * @param  loginDestinatario login do destinatário.
     * @return a mensagem mais antiga, ou {@code null} se não houver.
     */
    public Mensagem lerProximo(String loginDestinatario) {
        List<Mensagem> lista = getCache();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getDestinatario().equals(loginDestinatario))
                return lista.remove(i);
        }
        return null;
    }

    /**
     * Remove todas as mensagens destinadas ao login informado.
     * Chamado durante a remoção de conta.
     *
     * @param login login do usuário removido.
     */
    public void removerPorUsuario(String login) {
        Iterator<Mensagem> it = getCache().iterator();
        while (it.hasNext())
            if (it.next().getDestinatario().equals(login)) it.remove();
    }
}
