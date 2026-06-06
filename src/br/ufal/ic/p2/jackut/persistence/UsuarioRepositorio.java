package br.ufal.ic.p2.jackut.persistence;

import br.ufal.ic.p2.jackut.model.Usuario;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de usuários.
 * Serializa/desserializa {@link Usuario} em JSON, incluindo perfil,
 * lista de amigos e convites pendentes como arrays JSON nativos.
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

        // Perfil — chaves prefixadas com "perfil_"
        for (Map.Entry<String, Object> e : dados.entrySet()) {
            if (e.getKey().startsWith("perfil_") && e.getValue() != null) {
                usuario.getPerfil().setAtributo(e.getKey().substring(7), e.getValue().toString());
            }
        }

        // Amigos — array JSON
        for (String a : JsonUtil.getStringList(dados, "amigos")) {
            usuario.adicionarAmigo(a);
        }

        // Convites enviados — array JSON
        for (String c : JsonUtil.getStringList(dados, "convitesEnviados")) {
            usuario.adicionarConviteEnviado(c);
        }

        return usuario;
    }

    @Override
    protected Map<String, Object> serializar(Usuario u) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("login", u.getLogin());
        dados.put("senha", u.getSenha());
        dados.put("nome",  u.getNome());

        // Perfil
        for (Map.Entry<String, String> e : u.getPerfil().getAtributos().entrySet()) {
            dados.put("perfil_" + e.getKey(), e.getValue());
        }

        // Arrays JSON nativos
        dados.put("amigos",          JsonUtil.escArray(u.getAmigos()));
        dados.put("convitesEnviados", JsonUtil.escArray(u.getConvitesEnviados()));

        return dados;
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    public Usuario buscarPorLogin(String login) {
        for (Usuario u : getCache()) {
            if (u.getLogin().equals(login)) return u;
        }
        return null;
    }

    public void adicionar(Usuario usuario) {
        adicionarAoCache(usuario);
    }
}
