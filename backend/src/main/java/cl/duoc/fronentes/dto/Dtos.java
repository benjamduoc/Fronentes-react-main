package cl.duoc.fronentes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Objetos de entrada/salida de la API. Los nombres JSON coinciden con los que ya usa el frontend. */
public final class Dtos {
    private Dtos() {}

    // ---------- Auth ----------
    public record LoginRequest(@NotBlank @Email String correo, @NotBlank String contrasena) {}

    public record RegistroRequest(
            @JsonProperty("nombre_completo") @NotBlank @Size(max = 100) String nombreCompleto,
            @NotBlank @Pattern(regexp = "\\d{7,8}[0-9kK]", message = "RUT inválido (ej: 12345678K)") String rut,
            @NotBlank @Email @Size(max = 100) String correo,
            @NotBlank @Size(min = 4, max = 72, message = "La contraseña debe tener al menos 4 caracteres") String contrasena,
            @NotBlank String telefono,
            @NotBlank String region,
            @NotBlank String comuna) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record AuthResponse(String token, String refreshToken, UsuarioDto usuario) {}

    // ---------- Usuarios ----------
    public record UsuarioDto(
            String id,
            @JsonProperty("nombre_completo") String nombreCompleto,
            String rut,
            String correo,
            String telefono,
            String region,
            String comuna,
            String rol) {}

    public record UsuarioRequest(
            @JsonProperty("nombre_completo") @NotBlank @Size(max = 100) String nombreCompleto,
            @NotBlank @Email @Size(max = 100) String correo,
            @Size(min = 4, max = 72) String contrasena,
            @NotBlank String telefono,
            @NotBlank String region,
            @NotBlank String comuna,
            @NotBlank @Pattern(regexp = "admin|cliente", message = "El rol debe ser admin o cliente") String rol) {}

    public record PerfilRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 100) String correo,
            @NotBlank String telefono) {}

    // ---------- Catálogo ----------
    public record CategoriaDto(String id, String nombre) {}

    public record CategoriaRequest(@NotBlank @Size(max = 100) String nombre) {}

    public record ProductoDto(String id, String titulo, int precio, String imagen, String categoria, int stock, int oferta) {}

    public record ProductoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotNull @PositiveOrZero Integer precio,
            @NotNull @PositiveOrZero Integer stock,
            @PositiveOrZero Integer oferta,
            @NotBlank String imagen,
            @NotBlank String categoria) {}

    // ---------- Órdenes ----------
    public record ClienteDto(@NotBlank String nombre, @NotBlank String apellidos, @NotBlank @Email String correo) {}

    public record DireccionDto(
            @NotBlank @Size(min = 3, max = 150) String calle,
            @Size(max = 30) String departamento,
            @NotBlank String region,
            @NotBlank String comuna,
            @Size(max = 300) String indicaciones) {}

    public record ItemRequest(@NotBlank String id, @Min(1) int cantidad) {}

    public record ItemDto(String id, int cantidad, int precio) {}

    public record OrdenRequest(
            @NotNull @Valid ClienteDto cliente,
            @NotNull @Valid DireccionDto direccion,
            @NotEmpty List<@Valid ItemRequest> items) {}

    public record OrdenDto(
            String id,
            String usuario,
            String fecha,
            String estado,
            ClienteDto cliente,
            DireccionDto direccion,
            List<ItemDto> items) {}

    // ---------- Contacto ----------
    public record ContactoRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 100) String correo,
            @NotBlank @Size(max = 2000) String mensaje) {}

    public record ContactoDto(String id, String nombre, String correo, String mensaje, String fecha) {}
}
