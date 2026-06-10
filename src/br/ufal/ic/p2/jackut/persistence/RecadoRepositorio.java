package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Recado;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio de recados.
 * Mantem a fila de recados de todos os usuarios em ordem de chegada.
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
    protected Map<String, Object> serializar(Recado recado) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("remetente",    recado.getRemetente());
        dados.put("destinatario", recado.getDestinatario());
        dados.put("texto",        recado.getTexto());
        return dados;
    }

    /** Adiciona um recado ao final da fila. */
    public void adicionar(Recado recado) {
        adicionarAoCache(recado);
    }

    /**
     * Retorna e remove o primeiro recado do destinatario, ou null se nao houver.
     */
    public Recado lerProximo(String loginDestinatario) {
        List<Recado> cache = getCache();
        for (Recado r : cache) {
            if (r.getDestinatario().equals(loginDestinatario)) {
                removerDoCache(r);
                return r;
            }
        }
        return null;
    }
}