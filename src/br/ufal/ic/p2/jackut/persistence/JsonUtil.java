package br.ufal.ic.p2.jackut.persistence;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Utilitário de leitura e escrita de JSON sem dependências externas.
 *
 * <p>Implementa um parser recursivo descendente que suporta arrays de
 * objetos com valores do tipo {@code String}, {@code boolean},
 * {@code number} e arrays de {@code String}. Objetos aninhados
 * arbitrários não são suportados ? essa limitação é intencional para
 * manter o código simples e livre de dependências de terceiros.</p>
 *
 * <p>Falhas de I/O lançam {@link PersistenciaException} com a causa
 * original encadeada, em vez de {@code RuntimeException} genérica ou
 * capturas amplas de {@code Exception}.</p>
 *
 * <p>Esta classe é não-instanciável; todos os membros são estáticos.</p>
 */
public final class JsonUtil {

    private JsonUtil() {}

    // -------------------------------------------------------------------------
    // API pública ? leitura e escrita
    // -------------------------------------------------------------------------

    /**
     * Lê um arquivo JSON contendo um array de objetos e retorna
     * uma lista de mapas, um mapa por objeto.
     *
     * <p>Retorna lista vazia se o arquivo não existir.
     * Lança {@link PersistenciaException} se o arquivo existir mas
     * não puder ser lido ou estiver malformado.</p>
     *
     * @param  caminho caminho relativo do arquivo JSON.
     * @return lista de mapas representando os objetos lidos.
     * @throws PersistenciaException se a leitura ou o parse falharem.
     */
    public static List<Map<String, Object>> carregarLista(String caminho) {
        String conteudo = lerArquivo(caminho);
        if (conteudo == null || conteudo.trim().isEmpty()) return new ArrayList<>();
        try {
            return parseArray(conteudo.trim());
        } catch (RuntimeException e) {
            throw new PersistenciaException("Conteúdo JSON malformado em: " + caminho, e);
        }
    }

    /**
     * Salva uma lista de mapas como array JSON no arquivo especificado.
     * Cria os diretórios intermediários se necessário.
     *
     * <p>Valores cujo {@code toString()} começa com {@code '['} são
     * escritos como JSON bruto (arrays); os demais são escritos como
     * strings JSON escapadas.</p>
     *
     * @param caminho caminho relativo do arquivo de destino.
     * @param lista   lista de mapas a serializar.
     * @throws PersistenciaException se a escrita em disco falhar.
     */
    public static void salvarLista(String caminho, List<Map<String, Object>> lista) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < lista.size(); i++) {
            sb.append("  {");
            List<Map.Entry<String, Object>> entries = new ArrayList<>(lista.get(i).entrySet());
            for (int j = 0; j < entries.size(); j++) {
                Map.Entry<String, Object> e = entries.get(j);
                sb.append(escString(e.getKey())).append(": ").append(serializarValor(e.getValue()));
                if (j < entries.size() - 1) sb.append(", ");
            }
            sb.append("}");
            if (i < lista.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        escreverArquivo(caminho, sb.toString());
    }

    /**
     * Apaga o arquivo no caminho especificado, se existir.
     * Operação silenciosa caso o arquivo não exista.
     *
     * @param caminho caminho relativo do arquivo a apagar.
     */
    public static void deletarArquivo(String caminho) {
        new File(caminho).delete();
    }

    // -------------------------------------------------------------------------
    // API pública ? serialização
    // -------------------------------------------------------------------------

    /**
     * Escapa uma string para uso como valor JSON com aspas duplas.
     * Retorna {@code "null"} (literal JSON) se o valor for {@code null}.
     *
     * @param  s string a escapar.
     * @return representação JSON da string, incluindo as aspas.
     */
    public static String escString(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r")
                       .replace("\t", "\\t") + "\"";
    }

    /**
     * Serializa uma lista de strings como array JSON.
     * Exemplo de saída: {@code ["a", "b", "c"]}
     *
     * @param  lista lista a serializar; {@code null} ou vazia produz {@code []}.
     * @return representação JSON do array.
     */
    public static String escArray(List<String> lista) {
        if (lista == null || lista.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            sb.append(escString(lista.get(i)));
            if (i < lista.size() - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // API pública ? desserialização
    // -------------------------------------------------------------------------

    /**
     * Obtém o valor de uma chave do mapa como {@code String}.
     *
     * @param  m     mapa de dados.
     * @param  chave chave desejada.
     * @return valor como string, ou {@code null} se ausente ou igual a {@code "null"}.
     */
    public static String getString(Map<String, Object> m, String chave) {
        Object v = m.get(chave);
        if (v == null || "null".equals(v.toString())) return null;
        return v.toString();
    }

    /**
     * Obtém um campo de array JSON do mapa e o converte em {@code List<String>}.
     * Retorna lista vazia se a chave não existir ou o array estiver vazio.
     *
     * @param  m     mapa de dados.
     * @param  chave chave do campo de array.
     * @return lista de strings desserializada.
     */
    public static List<String> getStringList(Map<String, Object> m, String chave) {
        Object v = m.get(chave);
        if (v == null) return new ArrayList<>();
        String raw = v.toString().trim();
        if (raw.equals("[]") || raw.isEmpty()) return new ArrayList<>();
        return parseStringArray(raw);
    }

    // -------------------------------------------------------------------------
    // I/O interno ? exceções específicas de IOException
    // -------------------------------------------------------------------------

    private static String lerArquivo(String caminho) {
        File f = new File(caminho);
        if (!f.exists()) return null;
        try {
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao ler arquivo: " + caminho, e);
        }
    }

    private static void escreverArquivo(String caminho, String conteudo) {
        try {
            File f = new File(caminho);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            Files.write(f.toPath(), conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao escrever arquivo: " + caminho, e);
        }
    }

    // -------------------------------------------------------------------------
    // Parser JSON interno
    // -------------------------------------------------------------------------

    private static String serializarValor(Object valor) {
        if (valor == null) return "null";
        String s = valor.toString();
        return s.startsWith("[") ? s : escString(s);
    }

    private static List<Map<String, Object>> parseArray(String json) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        int i = avancarAte(json, 0, '[') + 1;
        while (i < json.length()) {
            i = pularEspacos(json, i);
            if (i >= json.length() || json.charAt(i) == ']') break;
            if (json.charAt(i) == '{') {
                int[] fim = new int[1];
                resultado.add(parseObjeto(json, i, fim));
                i = fim[0];
            }
            i = pularSeparador(json, i);
        }
        return resultado;
    }

    private static Map<String, Object> parseObjeto(String json, int inicio, int[] fimOut) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        int i = inicio + 1;
        while (i < json.length()) {
            i = pularEspacos(json, i);
            if (i >= json.length() || json.charAt(i) == '}') { fimOut[0] = i + 1; return mapa; }
            if (json.charAt(i) != '"') { i++; continue; }
            int[] chaveOut = new int[1];
            String chave = lerStringEscapada(json, i, chaveOut);
            i = chaveOut[0];
            i = pularAte(json, i, ':') + 1;
            i = pularEspacos(json, i);
            int[] valorOut = new int[1];
            Object valor = lerValor(json, i, valorOut);
            i = valorOut[0];
            mapa.put(chave, valor);
            i = pularSeparador(json, i);
        }
        fimOut[0] = i;
        return mapa;
    }

    private static String lerStringEscapada(String json, int inicio, int[] fimOut) {
        int i = inicio + 1;
        StringBuilder sb = new StringBuilder();
        while (i < json.length() && json.charAt(i) != '"') {
            if (json.charAt(i) == '\\') {
                i++;
                if (i < json.length()) {
                    switch (json.charAt(i)) {
                        case 'n':  sb.append('\n'); break;
                        case 't':  sb.append('\t'); break;
                        case 'r':  sb.append('\r'); break;
                        case '"':  sb.append('"');  break;
                        case '\\': sb.append('\\'); break;
                        default:   sb.append(json.charAt(i));
                    }
                }
            } else {
                sb.append(json.charAt(i));
            }
            i++;
        }
        fimOut[0] = i + 1;
        return sb.toString();
    }

    private static Object lerValor(String json, int i, int[] fimOut) {
        char c = json.charAt(i);
        if (c == '"') {
            int[] out = new int[1];
            String s = lerStringEscapada(json, i, out);
            fimOut[0] = out[0];
            return s;
        }
        if (c == '[') {
            int prof = 0, inicio = i;
            while (i < json.length()) {
                char ch = json.charAt(i);
                if (ch == '[') prof++;
                else if (ch == ']') { prof--; if (prof == 0) { fimOut[0] = i + 1; return json.substring(inicio, i + 1); } }
                i++;
            }
        }
        StringBuilder sb = new StringBuilder();
        while (i < json.length() && ",}]\n\r ".indexOf(json.charAt(i)) < 0) sb.append(json.charAt(i++));
        fimOut[0] = i;
        return sb.toString();
    }

    static List<String> parseStringArray(String json) {
        List<String> resultado = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return resultado;
        int i = avancarAte(json, 0, '[') + 1;
        while (i < json.length()) {
            i = pularEspacos(json, i);
            if (i >= json.length() || json.charAt(i) == ']') break;
            if (json.charAt(i) == '"') {
                int[] out = new int[1];
                resultado.add(lerStringEscapada(json, i, out));
                i = out[0];
            }
            i = pularSeparador(json, i);
        }
        return resultado;
    }

    private static int pularEspacos(String json, int i) {
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        return i;
    }

    private static int pularSeparador(String json, int i) {
        while (i < json.length() && (json.charAt(i) == ',' || Character.isWhitespace(json.charAt(i)))) i++;
        return i;
    }

    private static int avancarAte(String json, int inicio, char alvo) {
        int i = inicio;
        while (i < json.length() && json.charAt(i) != alvo) i++;
        return i;
    }

    private static int pularAte(String json, int inicio, char alvo) {
        int i = inicio;
        while (i < json.length() && json.charAt(i) != alvo) i++;
        return i;
    }
}
