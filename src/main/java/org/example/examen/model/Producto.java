package org.example.examen.model;

public abstract class Producto implements Vendible {
    private final String codigo;
    private String nombre;
    private String marcaOFranquicia;
    private double precioBase;
    private int stock;
    private EstadoProducto estado;
    private Proveedor proveedor;

    protected Producto(String codigo, String nombre, String marcaOFranquicia,
                       double precioBase, int stock, EstadoProducto estado, Proveedor proveedor) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo es obligatorio");
        }
        this.codigo = codigo.trim().toUpperCase();
        setNombre(nombre);
        setMarcaOFranquicia(marcaOFranquicia);
        setPrecioBase(precioBase);
        setStock(stock);
        this.estado = estado != null ? estado : EstadoProducto.DISPONIBLE;
        setProveedor(proveedor);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getMarcaOFranquicia() {
        return marcaOFranquicia;
    }

    public void setMarcaOFranquicia(String marcaOFranquicia) {
        if (marcaOFranquicia == null || marcaOFranquicia.isBlank()) {
            throw new IllegalArgumentException("La marca o franquicia es obligatoria");
        }
        this.marcaOFranquicia = marcaOFranquicia.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero");
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > 500) {
            throw new IllegalArgumentException("El stock debe ser mayor a 0 y menor a 500 unidades");
        }
        this.stock = stock;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de disponibilidad del producto es obligatoria");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio");
        }
        this.proveedor = proveedor;
    }

    @Override
    public void vender(int cantidad) {
        if (estado == EstadoProducto.DESCONTINUADO) {
            throw new IllegalStateException("No se puede vender un producto descontinuado.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a vender debe ser mayor que cero");
        }
        if (stock <= 0 || cantidad > stock) {
            throw new IllegalStateException("Stock insuficiente para realizar la venta");
        }
        stock -= cantidad;
        if (stock == 0) {
            estado = EstadoProducto.AGOTADO;
        }
    }
}