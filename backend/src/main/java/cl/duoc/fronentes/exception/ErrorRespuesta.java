package cl.duoc.fronentes.exception;

import java.util.List;

public record ErrorRespuesta(int status, String mensaje, List<String> errores) {
    public ErrorRespuesta(int status, String mensaje) {
        this(status, mensaje, List.of());
    }
}
