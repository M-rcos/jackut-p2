package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório unificado de relacionamentos do Jackut.
 *
 * <p>Armazena fãs, paqueras e inimigos em um único arquivo
 * {@code data/relacionamentos.json}, usando o campo {@code tipo}
 * como discriminador de subtipo. Ao desserializar, uma fábrica
 * interna recria o objeto do subtipo correto sem usar {@code instanceof}
 * em nenhum ponto.</p>
 *
 * <p>Os três subtipos suportados são identificados pelas constantes
 * {@code TIPO} de cada subclasse de {@link Relacionamento}:
 * {@code "fa"}, {@code "paquera"} e {@code "inimigo"}.</p>
 */
public class RelacionamentoRepositorio extends Repositorio<Relacionamento> {

    private static final String ARQUIVO = "data/relacionamentos.json";

    @Override
    protected String getCaminhoArquivo() { return ARQUIVO; }

    @Override
    protected Relacionamento deserializar(Map<String, Object> dados) {
        String tipo    = JsonUtil.getString(dados, "tipo");
        String origem  = JsonUtil.getString(dados, "origem");
        String destino = JsonUtil.getString(dados, "destino");
        return criarRelacionamento(tipo, origem, destino);
    }

    @Override
    protected Map<String, Object> serializar(Relacionamento r) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("tipo",    r.getTipo());
        dados.put("origem",  r.getOrigem());
        dados.put("destino", r.getDestino());
        return dados;
    }

    /**
     * Fábrica polimórfica: cria o subtipo correto de {@link Relacionamento}
     * com base no campo {@code tipo} lido do JSON.
     * Não usa {@code instanceof} nem {@code switch} em cascata.
     *
     * @throws PersistenciaException se o tipo for desconhecido.
     */
    private Relacionamento criarRelacionamento(String tipo, String origem, String destino) {
        if (RelacaoFa.TIPO.equals(tipo))      return new RelacaoFa(origem, destino);
        if (RelacaoPaquera.TIPO.equals(tipo)) return new RelacaoPaquera(origem, destino);
        if (RelacaoInimigo.TIPO.equals(tipo)) return new RelacaoInimigo(origem, destino);
        throw new PersistenciaException("Tipo de relacionamento desconhecido: " + tipo, null);
    }

    /**
     * Adiciona um relacionamento ao repositório.
     *
     * @param r relacionamento a adicionar.
     */
    public void adicionar(Relacionamento r) { adicionarAoCache(r); }

    /**
     * Verifica se existe um relacionamento do tipo, origem e destino informados.
     *
     * @param tipo    tipo do relacionamento ({@code "fa"}, {@code "paquera"} ou {@code "inimigo"}).
     * @param origem  login de quem declarou o relacionamento.
     * @param destino login de quem recebe o relacionamento.
     * @return {@code true} se o relacionamento existir.
     */
    public boolean existe(String tipo, String origem, String destino) {
        for (Relacionamento r : getCache())
            if (r.getTipo().equals(tipo) && r.getOrigem().equals(origem) && r.getDestino().equals(destino))
                return true;
        return false;
    }

    /**
     * Retorna todos os relacionamentos de um tipo com o destino informado.
     * Usado para listar fãs de um ídolo.
     *
     * @param tipo    tipo do relacionamento.
     * @param destino login do destino.
     * @return lista de relacionamentos correspondentes.
     */
    public List<Relacionamento> listarPorTipoEDestino(String tipo, String destino) {
        List<Relacionamento> resultado = new ArrayList<>();
        for (Relacionamento r : getCache())
            if (r.getTipo().equals(tipo) && r.getDestino().equals(destino)) resultado.add(r);
        return resultado;
    }

    /**
     * Retorna todos os relacionamentos de um tipo com a origem informada.
     * Usado para listar paqueras de um usuário.
     *
     * @param tipo   tipo do relacionamento.
     * @param origem login da origem.
     * @return lista de relacionamentos correspondentes.
     */
    public List<Relacionamento> listarPorTipoEOrigem(String tipo, String origem) {
        List<Relacionamento> resultado = new ArrayList<>();
        for (Relacionamento r : getCache())
            if (r.getTipo().equals(tipo) && r.getOrigem().equals(origem)) resultado.add(r);
        return resultado;
    }

    /**
     * Remove todos os relacionamentos que envolvem o login informado,
     * seja como origem ou destino.
     * Chamado durante a remoção de conta.
     *
     * @param login login do usuário removido.
     */
    public void removerPorUsuario(String login) {
        Iterator<Relacionamento> it = getCache().iterator();
        while (it.hasNext()) {
            Relacionamento r = it.next();
            if (r.getOrigem().equals(login) || r.getDestino().equals(login)) it.remove();
        }
    }
}
