package cl.duoc.fronentes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Línea de una orden. Guarda el precio vigente al momento de la compra. */
@Entity
@Table(name = "orden_items")
public class OrdenItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @Column(name = "producto_id", nullable = false, length = 10)
    private String productoId;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int precio;

    public OrdenItem() {}

    public OrdenItem(String productoId, int cantidad, int precio) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public void setOrden(Orden orden) { this.orden = orden; }
    public String getProductoId() { return productoId; }
    public int getCantidad() { return cantidad; }
    public int getPrecio() { return precio; }
}
