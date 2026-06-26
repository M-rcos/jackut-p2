package br.ufal.ic.p2.jackut.persistence;

/**
 * Exceção de infraestrutura lançada quando ocorre falha de leitura,
 * escrita ou interpretação dos arquivos de persistência.
 *
 * <p>Não herda de {@code JackutException} propositalmente: falhas de
 * persistência não são regras de negócio violadas pelo usuário, são
 * falhas técnicas da camada de infraestrutura (disco cheio, arquivo
 * corrompido, permissão negada, JSON malformado etc). Misturar os
 * dois tipos na mesma hierarquia tornaria ambíguo o que cada exceção
 * representa e dificultaria o tratamento diferenciado por quem chama.</p>
 */
public class PersistenciaException extends RuntimeException {

    /**
     * @param mensagem descrição da falha de infraestrutura.
     * @param causa    exceção original que motivou a falha, ou {@code null}.
     */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
