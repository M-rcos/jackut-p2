package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Comunidade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de comunidades do Jackut.
 *
 * <p>Persiste comunidades em {@code data/comunidades.json}.
 * O nome da comunidade é sua chave primária, por isso a busca
 * principal é feita por nome.</p>
 *
 * <p>Ao desserializar, o construtor de {@link Comunidade} já adiciona
 * o dono como primeiro membro; os demais membros persistidos são
 * adicionados depois, com verificação de duplicata via
 * {@link Comunidade#ehMembro(String)} para evitar inserção dupla
 * do dono.</p>
 */
public class ComunidadeRepositorio extends Repositorio<Comunidade> {

    private static final String ARQUIVO = "data/comunidades.json";

    @Override
    protected String getCaminhoArquivo() { return ARQUIVO; }

    @Override
    protected Comunidade deserializar(Map<String, Object> dados) {
        Comunidade c = new Comunidade(
            JsonUtil.getString(dados, "nome"),
            JsonUtil.getString(dados, "descricao"),
            JsonUtil.getString(dados, "dono")
        );
        for (String login : JsonUtil.getStringList(dados, "membros"))
            if (!c.ehMembro(login)) c.adicionarMembro(login);
        return c;
    }

    @Override
    protected Map<String, Object> serializar(Comunidade c) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("nome",      c.getNome());
        dados.put("descricao", c.getDescricao());
        dados.put("dono",      c.getDono());
        dados.put("membros",   JsonUtil.escArray(c.getMembros()));
        return dados;
    }

    /**
     * Busca uma comunidade pelo nome (chave primária).
     *
     * @param  nome nome da comunidade desejada.
     * @return a comunidade encontrada, ou {@code null} se não existir.
     */
    public Comunidade buscarPorNome(String nome) {
        for (Comunidade c : getCache())
            if (c.getNome().equals(nome)) return c;
        return null;
    }

    /**
     * Adiciona uma nova comunidade ao repositório.
     *
     * @param comunidade comunidade a adicionar.
     */
    public void adicionar(Comunidade comunidade) { adicionarAoCache(comunidade); }

    /**
     * Remove uma comunidade do repositório.
     * Chamado durante a remoção de conta do dono.
     *
     * @param comunidade comunidade a remover.
     */
    public void remover(Comunidade comunidade) { removerDoCache(comunidade); }

    /**
     * Retorna todas as comunidades cujo dono seja o login informado.
     * Usado pelo {@code RemocaoContaService} para excluir as comunidades
     * do usuário ao remover sua conta.
     *
     * @param  login login do dono.
     * @return lista de comunidades do dono.
     */
    public List<Comunidade> listarPorDono(String login) {
        List<Comunidade> resultado = new ArrayList<>();
        for (Comunidade c : getCache())
            if (c.getDono().equals(login)) resultado.add(c);
        return resultado;
    }

    /**
     * Retorna todas as comunidades cadastradas.
     * Usado pelo {@code RemocaoContaService} para remover o usuário
     * das listas de membros de comunidades das quais participava.
     *
     * @return cópia da lista de todas as comunidades.
     */
    public List<Comunidade> listarTodas() { return new ArrayList<>(getCache()); }
}
