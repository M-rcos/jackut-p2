package br.ufal.ic.p2.jackut.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Repositório genérico com cache em memória e persistência em JSON.
 *
 * <p>Centraliza o padrão carregar/modificar/salvar, eliminando repetição
 * nos repositórios concretos. Os dados são carregados do arquivo na
 * primeira vez que são necessários (<em>lazy loading</em>) e mantidos
 * em cache para o restante da execução. A gravação em disco ocorre
 * explicitamente via {@link #salvar()}, chamado por {@code encerrarSistema}.</p>
 *
 * <p>Aplica o padrão <strong>Template Method</strong>: {@link #salvar()} e
 * {@link #limpar()} são implementados aqui; os detalhes de serialização
 * de cada entidade ficam em {@link #deserializar(Map)} e
 * {@link #serializar(Object)}, abstratos nas subclasses.</p>
 *
 * @param <T> tipo da entidade gerenciada por este repositório.
 */
public abstract class Repositorio<T> {

    private List<T> cache;

    // -------------------------------------------------------------------------
    // Contrato para subclasses
    // -------------------------------------------------------------------------

    /**
     * @return caminho relativo do arquivo JSON onde os dados são persistidos.
     */
    protected abstract String getCaminhoArquivo();

    /**
     * Reconstrói uma entidade a partir de um mapa de campos lido do JSON.
     *
     * @param  dados mapa de campos desserializados pelo {@link JsonUtil}.
     * @return entidade reconstituída.
     */
    protected abstract T deserializar(Map<String, Object> dados);

    /**
     * Converte uma entidade em mapa de campos prontos para serialização JSON.
     *
     * @param  entidade entidade a converter.
     * @return mapa de campos.
     */
    protected abstract Map<String, Object> serializar(T entidade);

    // -------------------------------------------------------------------------
    // API para subclasses
    // -------------------------------------------------------------------------

    /**
     * Retorna o cache em memória, carregando do arquivo se necessário.
     *
     * @return lista mutável de entidades em cache.
     */
    protected List<T> getCache() {
        if (cache == null) {
            cache = new ArrayList<>();
            for (Map<String, Object> m : JsonUtil.carregarLista(getCaminhoArquivo())) {
                cache.add(deserializar(m));
            }
        }
        return cache;
    }

    /**
     * Adiciona uma entidade ao cache em memória.
     *
     * @param item entidade a adicionar.
     */
    protected void adicionarAoCache(T item) { getCache().add(item); }

    /**
     * Remove uma entidade do cache em memória.
     *
     * @param item entidade a remover.
     */
    protected void removerDoCache(T item) { getCache().remove(item); }

    // -------------------------------------------------------------------------
    // API pública
    // -------------------------------------------------------------------------

    /**
     * Persiste o estado atual do cache no arquivo JSON.
     * Deve ser chamado por {@code encerrarSistema}.
     *
     * @throws PersistenciaException se a escrita em disco falhar.
     */
    public void salvar() {
        List<Map<String, Object>> dados = new ArrayList<>();
        for (T item : getCache()) dados.add(serializar(item));
        JsonUtil.salvarLista(getCaminhoArquivo(), dados);
    }

    /**
     * Limpa o cache em memória e apaga o arquivo de persistência.
     * Deve ser chamado por {@code zerarSistema}.
     */
    public void limpar() {
        cache = new ArrayList<>();
        JsonUtil.deletarArquivo(getCaminhoArquivo());
    }
}
