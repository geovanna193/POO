package biblioteca.src.util;

import java.util.ArrayList;
import java.util.List;

/** Utilitário mínimo para gravar e ler registros CSV com campos entre aspas. */
public final class Csv {
    private Csv() {}

    public static String linha(String... campos) {
        return String.join(";", java.util.Arrays.stream(campos)
                .map(Csv::escapar).toList());
    }

    private static String escapar(String valor) {
        String seguro = valor == null ? "" : valor;
        return "\"" + seguro.replace("\"", "\"\"") + "\"";
    }

    public static List<String> analisar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean aspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '"') {
                if (aspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"'); i++;
                } else aspas = !aspas;
            } else if (c == ';' && !aspas) {
                campos.add(atual.toString()); atual.setLength(0);
            } else atual.append(c);
        }
        if (aspas) throw new IllegalArgumentException("Campo CSV com aspas não finalizadas.");
        campos.add(atual.toString());
        return campos;
    }
}