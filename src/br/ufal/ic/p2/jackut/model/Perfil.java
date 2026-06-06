package br.ufal.ic.p2.jackut.model;

import br.ufal.ic.p2.jackut.exceptions.AtributoNaoPreenchidoException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Perfil de um usuário no Jackut.
 * Armazena atributos arbitrários definidos pelo próprio usuário.
 */
public class Perfil {

    private final Map<String, String> atributos;

    public Perfil() {
        this.atributos = new LinkedHashMap<>();
    }

    /**
     * Retorna o valor do atributo.
     * @throws AtributoNaoPreenchidoException se o atributo não estiver preenchido.
     */
    public String getAtributo(String atributo) {
        String valor = atributos.get(atributo);
        if (valor == null) throw new AtributoNaoPreenchidoException();
        return valor;
    }

    public void setAtributo(String atributo, String valor) {
        atributos.put(atributo, valor);
    }

    /** Retorna visão imutável dos atributos, para uso pela camada de persistência. */
    public Map<String, String> getAtributos() {
        return Collections.unmodifiableMap(atributos);
    }
}
