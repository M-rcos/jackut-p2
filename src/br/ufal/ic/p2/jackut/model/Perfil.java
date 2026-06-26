package br.ufal.ic.p2.jackut.model;

import br.ufal.ic.p2.jackut.exceptions.AtributoNaoPreenchidoException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Perfil de um usuário no Jackut.
 *
 * <p>Armazena um conjunto aberto de atributos definidos pelo próprio
 * usuário via {@code editarPerfil}. Não existe um conjunto fixo de
 * campos: qualquer par chave-valor pode ser inserido.</p>
 *
 * <p>Usa {@link LinkedHashMap} internamente para preservar a ordem
 * de inserção dos atributos, o que garante saída determinística
 * ao serializar para JSON.</p>
 */
public class Perfil {

    private final Map<String, String> atributos;

    /** Constrói um perfil vazio. */
    public Perfil() {
        this.atributos = new LinkedHashMap<>();
    }

    /**
     * Retorna o valor de um atributo do perfil.
     *
     * @param  atributo nome do atributo desejado.
     * @return valor associado ao atributo.
     * @throws AtributoNaoPreenchidoException se o atributo ainda não foi preenchido.
     */
    public String getAtributo(String atributo) {
        String valor = atributos.get(atributo);
        if (valor == null) throw new AtributoNaoPreenchidoException();
        return valor;
    }

    /**
     * Define ou substitui o valor de um atributo do perfil.
     *
     * @param atributo nome do atributo a definir.
     * @param valor    novo valor do atributo.
     */
    public void setAtributo(String atributo, String valor) {
        atributos.put(atributo, valor);
    }

    /**
     * Retorna uma visão imutável dos atributos do perfil.
     *
     * <p>Uso exclusivo da camada de persistência para serialização.
     * Código de domínio deve usar {@link #getAtributo(String)}.</p>
     *
     * @return mapa imutável de atributos na ordem de inserção.
     */
    public Map<String, String> getAtributos() {
        return Collections.unmodifiableMap(atributos);
    }
}
