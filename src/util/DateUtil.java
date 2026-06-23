package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String formatar(LocalDate data) {
        return data == null ? "null" : data.format(FMT);
    }

    public static LocalDate parsear(String texto) {
        if (texto == null || texto.isBlank() || "null".equalsIgnoreCase(texto.trim())) {
            return null;
        }

        try {
            return LocalDate.parse(texto.trim(), FMT);
        } catch (Exception e) {
            return null;
        }
    }
}
