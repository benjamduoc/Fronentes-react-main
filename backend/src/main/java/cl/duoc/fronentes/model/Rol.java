package cl.duoc.fronentes.model;

public enum Rol {
    ADMIN, CLIENTE;

    /** Valor que usa el frontend ("admin" / "cliente"). */
    public String valor() {
        return name().toLowerCase();
    }

    public static Rol desde(String valor) {
        return valueOf(valor.trim().toUpperCase());
    }
}
