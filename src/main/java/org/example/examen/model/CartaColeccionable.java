package org.example.examen.model;

public class CartaColeccionable extends Producto {
    private RarezaCarta rareza;
    private EdicionCarta edicion;

    public CartaColeccionable(String codigo, String nombre, String marcaOFranquicia,
                              double precioBase, int stock, EstadoProducto estado, Proveedor proveedor,
                              RarezaCarta rareza, EdicionCarta edicion) {
        super(codigo, nombre, marcaOFranquicia, precioBase, stock, estado, proveedor);
        if (!getCodigo().matches("^TC-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato TC-0001.");
        }
        setRareza(rareza);
        setEdicion(edicion);
    }

    public RarezaCarta getRareza() {
        return rareza;
    }

    public void setRareza(RarezaCarta rareza) {
        if (rareza == null) {
            throw new IllegalArgumentException("La rareza es obligatoria");
        }
        this.rareza = rareza;
    }

    public EdicionCarta getEdicion() {
        return edicion;
    }

    public void setEdicion(EdicionCarta edicion) {
        if (edicion == null) {
            throw new IllegalArgumentException("La edicion es obligatoria");
        }
        this.edicion = edicion;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioBase() * (1 + rareza.getPorcentajeExtra());
    }
}