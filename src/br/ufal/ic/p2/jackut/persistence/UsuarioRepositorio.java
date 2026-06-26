package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Usuario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de usuários do Jackut.
 *
 * <p>Serializa e desserializa objetos {@link Usuario} em
 * {@code data/usuarios.json}, incluindo credenciais, perfil (com
 * prefixo {@code perfil_} nos campos), lista de amigos confirmados,
 * convites pendentes e comunidades ? todos como arrays JSON nativos.</p>
 *
 * <p>O prefixo {@code perfil_} distingue os atributos livres do perfil
 * dos campos fixos do usuário no mesmo objeto JSON, evitando a
 * necessidade de objetos aninhados.</p>
 */
public class UsuarioRepositorio extends Repositorio<Usuario> {

    private static final String ARQUIVO = "data/usuarios.json";

    @Override
    protected String getCaminhoArquivo() { return ARQUIVO; }

    @Override
    protected Usuario deserializar(Map<String, Object> dados) {
        String login = JsonUtil.getString(dados, "login");
        String senha = JsonUtil.getString(dados, "senha");
        String nome  = JsonUtil.getString(dados, "nome");

        Usuario usuario = new Usuario(login, senha, nome != null ? nome : "");

        for (Map.Entry<String, Object> e : dados.entrySet()) {
            if (e.getKey().startsWith("perfil_") && e.getValue() != null) {
                usuario.getPerfil().setAtributo(e.getKey().substring(7), e.getValue().toString());
            }
        }
        for (String a : JsonUtil.getStringList(dados, "amigos"))
            usuario.adicionarAmigo(a);
        for (String c : JsonUtil.getStringList(dados, "convitesEnviados"))
            usuario.adicionarConviteEnviado(c);
        for (String n : JsonUtil.getStringList(dados, "comunidades"))
            usuario.adicionarComunidade(n);

        return usuario;
    }

    @Override
    protected Map<String, Object> serializar(Usuario u) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("login", u.getLogin());
        dados.put("senha", u.getSenha());
        dados.put("nome",  u.getNome());
        for (Map.Entry<String, String> e : u.getPerfil().getAtributos().entrySet())
            dados.put("perfil_" + e.getKey(), e.getValue());
        dados.put("amigos",           JsonUtil.escArray(u.getAmigos()));
        dados.put("convitesEnviados", JsonUtil.escArray(u.getConvitesEnviados()));
        dados.put("comunidades",      JsonUtil.escArray(u.getComunidades()));
        return dados;
    }

    /**
     * Busca um usuário pelo login.
     *
     * @param  login login do usuário desejado.
     * @return o usuário encontrado, ou {@code null} se não existir.
     */
    public Usuario buscarPorLogin(String login) {
        for (Usuario u : getCache())
            if (u.getLogin().equals(login)) return u;
        return null;
    }

    /**
     * Adiciona um novo usuário ao repositório.
     *
     * @param usuario usuário a adicionar.
     */
    public void adicionar(Usuario usuario) { adicionarAoCache(usuario); }

    /**
     * Remove um usuário do repositório.
     * Chamado durante a remoção de conta.
     *
     * @param usuario usuário a remover.
     */
    public void remover(Usuario usuario) { removerDoCache(usuario); }

    /**
     * Retorna todos os usuários cadastrados.
     * Usado exclusivamente pelo {@code RemocaoContaService} para
     * atualizar listas de amigos e comunidades após remoção de conta.
     *
     * @return cópia da lista de todos os usuários.
     */
    public List<Usuario> listarTodos() { return new ArrayList<>(getCache()); }
}
