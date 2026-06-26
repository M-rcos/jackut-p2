package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.*;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

/**
 * Serviço responsável pelas regras de negócio de gerenciamento de usuários.
 *
 * <p>Cobre criação de conta, autenticação e consulta/edição de atributos
 * de perfil. Não depende de {@code SessaoService}: a autenticação aqui
 * é a operação primitiva sobre a qual o {@code SessaoService} é construído,
 * então a dependência deve ser no sentido contrário.</p>
 *
 * <p>Operações que exigem uma sessão ativa (como editar perfil) ficam
 * no {@link PerfilService}, que depende de ambos este serviço e o
 * {@code SessaoService}.</p>
 */
public class UsuarioService {

    private final UsuarioRepositorio repositorio;

    /**
     * @param repositorio repositório de usuários a usar.
     */
    public UsuarioService(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Cria um novo usuário com as credenciais e nome informados.
     *
     * @param login login desejado (não pode ser nulo ou vazio).
     * @param senha senha de acesso (não pode ser nula ou vazia).
     * @param nome  nome de exibição (pode ser string vazia).
     * @throws LoginInvalidoException  se o login for nulo ou composto só de espaços.
     * @throws SenhaInvalidaException  se a senha for nula ou composta só de espaços.
     * @throws ContaJaExisteException  se o login já estiver em uso.
     */
    public void criarUsuario(String login, String senha, String nome) {
        if (login == null || login.trim().isEmpty()) throw new LoginInvalidoException();
        if (senha == null || senha.trim().isEmpty()) throw new SenhaInvalidaException();
        if (repositorio.buscarPorLogin(login) != null) throw new ContaJaExisteException();
        repositorio.adicionar(new Usuario(login, senha, nome != null ? nome : ""));
    }

    /**
     * Valida as credenciais fornecidas e retorna o usuário autenticado.
     *
     * @param  login login do usuário.
     * @param  senha senha do usuário.
     * @return o usuário correspondente às credenciais.
     * @throws LoginOuSenhaInvalidosException se as credenciais forem incorretas ou ausentes.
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
     * Retorna o valor de um atributo de um usuário identificado por login.
     *
     * <p>O atributo {@code nome} é sempre acessível e nunca lança
     * {@code AtributoNaoPreenchidoException}. Os demais atributos são
     * livres e exigem preenchimento prévio via {@code editarPerfil}.</p>
     *
     * @param  login    login do usuário.
     * @param  atributo nome do atributo desejado.
     * @return valor do atributo.
     * @throws UsuarioNaoCadastradoException  se o login não existir no sistema.
     * @throws AtributoNaoPreenchidoException se o atributo não tiver sido preenchido.
     */
    public String getAtributo(String login, String atributo) {
        Usuario usuario = repositorio.buscarPorLogin(login);
        if (usuario == null) throw new UsuarioNaoCadastradoException();
        if ("nome".equals(atributo)) return usuario.getNome();
        return usuario.getPerfil().getAtributo(atributo);
    }

    /**
     * Define ou atualiza um atributo livre no perfil do usuário.
     * Este método recebe o objeto {@link Usuario} já resolvido;
     * a resolução da sessão fica a cargo do {@link PerfilService}.
     *
     * @param usuario  usuário cujo perfil será editado.
     * @param atributo nome do atributo.
     * @param valor    novo valor do atributo.
     */
    public void editarPerfil(Usuario usuario, String atributo, String valor) {
        usuario.getPerfil().setAtributo(atributo, valor);
    }

    /** Persiste todos os usuários no arquivo JSON. */
    public void salvar() { repositorio.salvar(); }

    /** Apaga todos os usuários do cache e do arquivo JSON. */
    public void limpar() { repositorio.limpar(); }
}
