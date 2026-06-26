package br.ufal.ic.p2.jackut.exceptions;

/**
 * Exceção base para todas as violações de regra de negócio do Jackut.
 *
 * <p>Toda exceção lançada por uma regra de domínio herda desta classe,
 * o que permite ao framework EasyAccept capturar e comparar a mensagem
 * sem precisar conhecer cada subtipo específico.</p>
 *
 * <p>Por herdar de {@link RuntimeException}, dispensa declarações de
 * {@code throws} em toda a cadeia de chamada, mantendo as assinaturas
 * dos métodos limpas.</p>
 */
public abstract class JackutException extends RuntimeException {

    /**
     * @param mensagem descrição da regra de negócio violada,
     *                 exatamente como esperada pelo EasyAccept.
     */
    public JackutException(String mensagem) {
        super(mensagem);
    }
}
