package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

/**
 * Serviço responsável pelas regras de negócio relacionadas a usuários.
 */
public class UsuarioService {

    private final UsuarioRepositorio repositorio;

    public UsuarioService(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Cria um novo usuário.
     * @throws LoginInvalidoException   se o login for nulo ou vazio.
     * @throws SenhaInvalidaException   se a senha for nula ou vazia.
     * @throws ContaJaExisteException   se o login já estiver em uso.
     */
    public void criarUsuario(String login, String senha, String nome) {
        if (login == null || login.trim().isEmpty()) throw new LoginInvalidoException();
        if (senha == null || senha.trim().isEmpty()) throw new SenhaInvalidaException();
        if (repositorio.buscarPorLogin(login) != null) throw new ContaJaExisteException();
        repositorio.adicionar(new Usuario(login, senha, nome != null ? nome : ""));
    }

    /**
     * Valida as credenciais e retorna o usuário.
     * @throws LoginOuSenhaInvalidosException se login ou senha estiverem incorretos.
     */
    public Usuario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty()
                || senha == null || senha.trim().isEmpty()) {
            throw new LoginOuSenhaInvalidosException();
        }
        Usuario usuario = repositorio.buscarPorLogin(login);
        if (usuario == null || !usuario.getSenha().equals(senha)) {
            throw new LoginOuSenhaInvalidosException();
        }
        return usuario;
    }

    /**
     * Retorna um atributo do perfil de um usuário.
     * @throws UsuarioNaoCadastradoException  se o login não existir.
     * @throws AtributoNaoPreenchidoException se o atributo não tiver sido preenchido.
     */
    public String getAtributo(String login, String atributo) {
        Usuario usuario = repositorio.buscarPorLogin(login);
        if (usuario == null) throw new UsuarioNaoCadastradoException();
        if ("nome".equals(atributo)) return usuario.getNome();
        return usuario.getPerfil().getAtributo(atributo);
    }

    /** Edita um atributo do perfil do usuário associado à sessão. */
    public void editarPerfil(Usuario usuario, String atributo, String valor) {
        usuario.getPerfil().setAtributo(atributo, valor);
    }

    public void salvar() { repositorio.salvar(); }
    public void limpar() { repositorio.limpar(); }
}
