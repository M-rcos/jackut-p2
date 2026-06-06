package br.ufal.ic.p2.jackut.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Repositório genérico com cache em memória.
 * Centraliza o padrão carregar/modificar/salvar.
 *
 * @param <T> tipo da entidade gerenciada.
 */
public abstract class Repositorio<T> {

    private List<T> cache;

    protected abstract String getCaminhoArquivo();
    protected abstract T deserializar(Map<String, Object> dados);
    protected abstract Map<String, Object> serializar(T entidade);

    protected List<T> getCache() {
        if (cache == null) {
            cache = new ArrayList<>();
            for (Map<String, Object> m : JsonUtil.carregarLista(getCaminhoArquivo())) {
                cache.add(deserializar(m));
            }
        }
        return cache;
    }

    protected void adicionarAoCache(T item) { getCache().add(item); }
    protected void removerDoCache(T item)    { getCache().remove(item); }

    public void salvar() {
        List<Map<String, Object>> dados = new ArrayList<>();
        for (T item : getCache()) dados.add(serializar(item));
        JsonUtil.salvarLista(getCaminhoArquivo(), dados);
    }

    public void limpar() {
        cache = new ArrayList<>();
        JsonUtil.deletarArquivo(getCaminhoArquivo());
    }
}
