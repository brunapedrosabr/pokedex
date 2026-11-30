package br.pucminas.pokedex.seed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lê os comandos {@code INSERT INTO ... VALUES ...} do Script_Pokedex.sql.
 *
 * <p>Não precisa de banco relacional: o script é tratado como texto e cada linha inserida vira um
 * {@code Map<coluna, valor>}. O resultado é agrupado pelo nome da tabela, na ordem do arquivo.
 *
 * <p>Exemplo: {@code INSERT INTO Types (`ID_Type`, `Type`) VALUES (0, 'Typeless'), (1, 'Normal');}
 * vira {@code {"Types": [{ID_Type=0, Type=Typeless}, {ID_Type=1, Type=Normal}]}}.
 */
public final class SqlScriptParser {

    private final String sql;
    private int pos;

    private SqlScriptParser(String sql) {
        this.sql = sql;
    }

    /** Devolve as linhas de cada tabela: nome da tabela → lista de linhas (coluna → valor). */
    public static Map<String, List<Map<String, String>>> parse(String sql) {
        return new SqlScriptParser(sql).parseAll();
    }

    private Map<String, List<Map<String, String>>> parseAll() {
        Map<String, List<Map<String, String>>> tables = new LinkedHashMap<>();
        while (skipToKeyword("INSERT")) {
            expectKeyword("INTO");
            String table = readIdentifier();
            List<String> columns = readColumnList();
            expectKeyword("VALUES");

            List<Map<String, String>> rows = tables.computeIfAbsent(table, t -> new ArrayList<>());
            while (true) {
                skipSpaceAndComments();
                if (peek() != '(') break;
                List<String> values = readValueTuple();
                if (values.size() != columns.size()) {
                    throw error("A tabela " + table + " tem " + columns.size() + " colunas, mas a linha tem "
                            + values.size() + " valores");
                }
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 0; i < columns.size(); i++) {
                    row.put(columns.get(i), values.get(i));
                }
                rows.add(row);
                skipSpaceAndComments();
                if (peek() == ',') {
                    pos++;
                } else {
                    break;
                }
            }
        }
        return tables;
    }

    /** Avança até a próxima ocorrência da palavra (fora de textos entre aspas). */
    private boolean skipToKeyword(String keyword) {
        while (pos < sql.length()) {
            skipSpaceAndComments();
            if (pos >= sql.length()) return false;
            char c = peek();
            if (c == '\'' || c == '`') {
                readQuoted(c);
            } else if (matchesKeyword(keyword)) {
                pos += keyword.length();
                return true;
            } else {
                pos++;
            }
        }
        return false;
    }

    private void expectKeyword(String keyword) {
        skipSpaceAndComments();
        if (!matchesKeyword(keyword)) throw error("Esperava " + keyword);
        pos += keyword.length();
    }

    private boolean matchesKeyword(String keyword) {
        int end = pos + keyword.length();
        if (end > sql.length()) return false;
        if (!sql.regionMatches(true, pos, keyword, 0, keyword.length())) return false;
        boolean startOk = pos == 0 || !Character.isLetterOrDigit(sql.charAt(pos - 1));
        boolean endOk = end == sql.length() || !Character.isLetterOrDigit(sql.charAt(end));
        return startOk && endOk;
    }

    private String readIdentifier() {
        skipSpaceAndComments();
        if (peek() == '`') return readQuoted('`');
        int start = pos;
        while (pos < sql.length() && (Character.isLetterOrDigit(peek()) || peek() == '_')) pos++;
        if (start == pos) throw error("Esperava o nome de uma tabela ou coluna");
        return sql.substring(start, pos);
    }

    private List<String> readColumnList() {
        skipSpaceAndComments();
        expectChar('(');
        List<String> columns = new ArrayList<>();
        while (true) {
            columns.add(readIdentifier());
            skipSpaceAndComments();
            if (peek() == ',') {
                pos++;
            } else {
                expectChar(')');
                return columns;
            }
        }
    }

    private List<String> readValueTuple() {
        expectChar('(');
        List<String> values = new ArrayList<>();
        while (true) {
            skipSpaceAndComments();
            if (peek() == '\'') {
                values.add(readQuoted('\''));
            } else {
                int start = pos;
                while (pos < sql.length() && peek() != ',' && peek() != ')') pos++;
                String raw = sql.substring(start, pos).trim();
                values.add(raw.equalsIgnoreCase("NULL") ? null : raw);
            }
            skipSpaceAndComments();
            if (peek() == ',') {
                pos++;
            } else {
                expectChar(')');
                return values;
            }
        }
    }

    /** Lê um texto entre aspas. Aspas duplicadas ('') representam uma aspa (ex.: 'Farfetch''d'). */
    private String readQuoted(char quote) {
        expectChar(quote);
        StringBuilder text = new StringBuilder();
        while (pos < sql.length()) {
            char c = sql.charAt(pos++);
            if (c == quote) {
                if (pos < sql.length() && sql.charAt(pos) == quote) {
                    text.append(quote);
                    pos++;
                } else {
                    return text.toString();
                }
            } else if (c == '\\' && quote == '\'' && pos < sql.length()) {
                text.append(sql.charAt(pos++));
            } else {
                text.append(c);
            }
        }
        throw error("Texto entre aspas não foi fechado");
    }

    private void skipSpaceAndComments() {
        while (pos < sql.length()) {
            char c = peek();
            if (Character.isWhitespace(c)) {
                pos++;
            } else if (sql.startsWith("--", pos) || c == '#') {
                while (pos < sql.length() && peek() != '\n') pos++;
            } else if (sql.startsWith("/*", pos)) {
                int end = sql.indexOf("*/", pos + 2);
                pos = end < 0 ? sql.length() : end + 2;
            } else {
                return;
            }
        }
    }

    private void expectChar(char expected) {
        if (peek() != expected) throw error("Esperava '" + expected + "'");
        pos++;
    }

    private char peek() {
        return pos < sql.length() ? sql.charAt(pos) : '\0';
    }

    private IllegalStateException error(String message) {
        int line = 1;
        for (int i = 0; i < Math.min(pos, sql.length()); i++) {
            if (sql.charAt(i) == '\n') line++;
        }
        return new IllegalStateException(message + " (Script_Pokedex.sql, linha " + line + ")");
    }

    /** Lê uma coluna numérica de uma linha do script. */
    public static int toInt(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null) {
            throw new IllegalStateException("Coluna " + column + " vazia na linha " + row);
        }
        return Integer.parseInt(value.trim());
    }
}
