package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Conversões entre texto e número/data no padrão brasileiro.
 * (Não usa Swing: pode ser usado pelo Model e pelo Controller.)
 */
public final class Formato {

    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Formato() { }

    /** 10.0 -> "10" · 2.5 -> "2,5" */
    public static String numero(double valor) {
        if (valor == Math.rint(valor)) return String.valueOf((long) valor);
        String s = String.format(java.util.Locale.ROOT, "%.2f", valor);
        s = s.replaceAll("0+$", "");
        return s.replace('.', ',');
    }

    /** "2,5" -> 2.5 · texto inválido -> null */
    public static Double lerNumero(String texto) {
        if (texto == null) return null;
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** "texto inteiro" -> Integer · inválido -> null */
    public static Integer lerInteiro(String texto) {
        if (texto == null) return null;
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** "dd/mm/aaaa" -> LocalDate · inválida -> null */
    public static LocalDate lerData(String texto) {
        if (texto == null) return null;
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (Exception e) {
            return null;
        }
    }

    public static String data(LocalDate data) {
        return data == null ? "" : data.format(DATA);
    }
}
