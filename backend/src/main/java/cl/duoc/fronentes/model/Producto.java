package cl.duoc.fronentes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @Column(length = 10)
    private String id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false)
    private int precio;

    @Column(nullable = false)
    private int stock;

    /** Precio de oferta; 0 significa sin oferta. */
    @Column(nullable = false)
    private int oferta;

    @Column(nullable = false, length = 255)
    private String imagen;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getOferta() { return oferta; }
    public void setOferta(int oferta) { this.oferta = oferta; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public int precioFinal() {
        return oferta > 0 ? oferta : precio;
    }
}
