package cl.duoc.fronentes.service;

import java.util.Collection;

/** Genera identificadores con el formato del frontend: PR001, CT01, US001, OC0001... */
final class IdGenerador {
    private IdGenerador() {}

    static String siguiente(String prefijo, int largo, Collection<String> existentes) {
        int mayor = existentes.stream().mapToInt(id -> {
            try {
                return Integer.parseInt(id.replace(prefijo, ""));
            } catch (NumberFormatException e) {
                return 0;
            }
        }).max().orElse(0);
        return prefijo + String.format("%0" + largo + "d", mayor + 1);
    }
}
