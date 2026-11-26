package cl.duoc.fronentes.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordenes")
public class Orden {
    @Id
    @Column(length = 10)
    private String id;

    /** Nulo cuando compra un invitado. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "cliente_nombre", nullable = false, length = 100)
    private String clienteNombre;
    @Column(name = "cliente_apellidos", nullable = false, length = 100)
    private String clienteApellidos;
    @Column(name = "cliente_correo", nullable = false, length = 100)
    private String clienteCorreo;

    @Column(name = "dir_calle", nullable = false, length = 150)
    private String dirCalle;
    @Column(name = "dir_departamento", length = 30)
    private String dirDepartamento;
    @Column(name = "dir_region", nullable = false, length = 50)
    private String dirRegion;
    @Column(name = "dir_comuna", nullable = false, length = 80)
    private String dirComuna;
    @Column(name = "dir_indicaciones", length = 300)
    private String dirIndicaciones;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrdenItem> items = new ArrayList<>();

    public void agregarItem(OrdenItem item) {
        item.setOrden(this);
        items.add(item);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String v) { this.clienteNombre = v; }
    public String getClienteApellidos() { return clienteApellidos; }
    public void setClienteApellidos(String v) { this.clienteApellidos = v; }
    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String v) { this.clienteCorreo = v; }
    public String getDirCalle() { return dirCalle; }
    public void setDirCalle(String v) { this.dirCalle = v; }
    public String getDirDepartamento() { return dirDepartamento; }
    public void setDirDepartamento(String v) { this.dirDepartamento = v; }
    public String getDirRegion() { return dirRegion; }
    public void setDirRegion(String v) { this.dirRegion = v; }
    public String getDirComuna() { return dirComuna; }
    public void setDirComuna(String v) { this.dirComuna = v; }
    public String getDirIndicaciones() { return dirIndicaciones; }
    public void setDirIndicaciones(String v) { this.dirIndicaciones = v; }
    public List<OrdenItem> getItems() { return items; }
    public void setItems(List<OrdenItem> items) { this.items = items; }
}
