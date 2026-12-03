package org.example.examen.model;

public class Videojuego extends Producto {
    private Plataforma plataforma;
    private Clasificacion clasificacion;

    public Videojuego(String codigo, String nombre, String marcaOFranquicia,
                      double precioBase, int stock, EstadoProducto estado, Proveedor proveedor,
                      Plataforma plataforma, Clasificacion clasificacion) {
        super(codigo, nombre, marcaOFranquicia, precioBase, stock, estado, proveedor);
        if (!getCodigo().matches("^VG-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo debe tener el formato VG-0001");
        }
        setPlataforma(plataforma);
        setClasificacion(clasificacion);
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(Plataforma plataforma) {
        if (plataforma == null) {
            throw new IllegalArgumentException("La plataforma es obligatoria");
        }
        this.plataforma = plataforma;
    }

    public Clasificacion getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(Clasificacion clasificacion) {
        if (clasificacion == null) {
            throw new IllegalArgumentException("La clasificacion es obligatoria");
        }
        this.clasificacion = clasificacion;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioBase() * 1.15;
    }
}