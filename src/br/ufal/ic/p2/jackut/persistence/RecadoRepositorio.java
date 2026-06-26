package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Recado;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de recados do Jackut.
 *
 * <p>Mantém uma única fila global de recados ordenada por chegada,
 * persistida em {@code data/recados.json}. A leitura é destrutiva:
 * ao ler, o recado é removido da fila. A busca por destinatário é
 * feita percorrendo a lista e retornando o primeiro recado que
 * corresponda ao login informado.</p>
 */
public class RecadoRepositorio extends Repositorio<Recado> {

    private static final String ARQUIVO = "data/recados.json";

    @Override
    protected String getCaminhoArquivo() { return ARQUIVO; }

    @Override
    protected Recado deserializar(Map<String, Object> dados) {
        return new Recado(
            JsonUtil.getString(dados, "remetente"),
            JsonUtil.getString(dados, "destinatario"),
            JsonUtil.getString(dados, "texto")
        );
    }

    @Override
    protected Map<String, Object> serializar(Recado r) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("remetente",    r.getRemetente());
        dados.put("destinatario", r.getDestinatario());
        dados.put("texto",        r.getTexto());
        return dados;
    }

    /**
     * Adiciona um recado ao final da fila global.
     *
     * @param recado recado a enfileirar.
     */
    public void adicionar(Recado recado) { adicionarAoCache(recado); }

    /**
     * Retorna e remove o primeiro recado destinado ao login informado.
     *
     * @param  loginDestinatario login do destinatário.
     * @return o recado mais antigo para este destinatário, ou {@code null} se não houver.
     */
    public Recado lerProximo(String loginDestinatario) {
        List<Recado> lista = getCache();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getDestinatario().equals(loginDestinatario))
                return lista.remove(i);
        }
        return null;
    }

    /**
     * Remove todos os recados enviados por ou destinados ao login informado.
     * Chamado durante a remoção de conta para limpar todas as referências
     * ao usuário removido.
     *
     * @param login login do usuário removido.
     */
    public void removerPorUsuario(String login) {
        Iterator<Recado> it = getCache().iterator();
        while (it.hasNext()) {
            Recado r = it.next();
            if (r.getRemetente().equals(login) || r.getDestinatario().equals(login))
                it.remove();
        }
    }
}
