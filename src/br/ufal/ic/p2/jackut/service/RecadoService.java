package br.ufal.ic.p2.jackut.service;

import br.ufal.ic.p2.jackut.exceptions.NaoHaRecadosException;
import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoCadastradoException;
import br.ufal.ic.p2.jackut.exceptions.UsuarioNaoPodeEnviarRecadoParaSiMesmoException;
import br.ufal.ic.p2.jackut.model.Recado;
import br.ufal.ic.p2.jackut.model.Usuario;
import br.ufal.ic.p2.jackut.persistence.RecadoRepositorio;
import br.ufal.ic.p2.jackut.persistence.UsuarioRepositorio;

/**
 * Serviço responsável pelo envio e leitura de recados entre usuários.
 */
public class RecadoService {

    private final RecadoRepositorio  recadoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public RecadoService(RecadoRepositorio recadoRepositorio,
                         UsuarioRepositorio usuarioRepositorio) {
        this.recadoRepositorio  = recadoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /**
     * Envia um recado do remetente para o destinatário.
     *
     * @throws UsuarioNaoPodeEnviarRecadoParaSiMesmoException se remetente == destinatário.
     * @throws UsuarioNaoCadastradoException                  se o destinatário não existir.
     */
    public void enviarRecado(Usuario remetente, String loginDestinatario, String texto) {
        if (remetente.getLogin().equals(loginDestinatario)) {
            throw new UsuarioNaoPodeEnviarRecadoParaSiMesmoException();
        }
        if (usuarioRepositorio.buscarPorLogin(loginDestinatario) == null) {
            throw new UsuarioNaoCadastradoException();
        }
        recadoRepositorio.adicionar(new Recado(remetente.getLogin(), loginDestinatario, texto));
    }

    /**
     * Lê e remove o primeiro recado do usuário.
     *
     * @throws NaoHaRecadosException se não houver recados.
     */
    public String lerRecado(Usuario destinatario) {
        Recado recado = recadoRepositorio.lerProximo(destinatario.getLogin());
        if (recado == null) throw new NaoHaRecadosException();
        return recado.getTexto();
    }

    public void salvar() { recadoRepositorio.salvar(); }
    public void limpar() { recadoRepositorio.limpar(); }
}
