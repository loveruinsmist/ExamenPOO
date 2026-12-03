package org.example.examen.repository;

import org.example.examen.database.ConexionBDD;
import org.example.examen.model.CartaColeccionable;
import org.example.examen.model.Clasificacion;
import org.example.examen.model.EdicionCarta;
import org.example.examen.model.EstadoProducto;
import org.example.examen.model.Plataforma;
import org.example.examen.model.Producto;
import org.example.examen.model.Proveedor;
import org.example.examen.model.RarezaCarta;
import org.example.examen.model.Videojuego;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {

    private static final String BASE_SELECT =
            "SELECT pr.codigo, pr.tipo_producto, pr.nombre, pr.marca_franquicia, " +
                    "pr.precio_base, pr.stock, pr.estado, pr.id_proveedor, " +
                    "pr.plataforma, pr.clasificacion, pr.rareza, pr.edicion, " +
                    "pv.rut, pv.nombre_empresa, pv.telefono, pv.correo " +
                    "FROM productos pr " +
                    "JOIN proveedores pv ON pr.id_proveedor = pv.id_proveedor ";

    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY pr.codigo";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public List<Producto> buscarPorCodigoONombre(String filtro) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE UPPER(pr.codigo) LIKE UPPER(?) OR UPPER(pr.nombre) LIKE UPPER(?) ORDER BY pr.codigo";
        String patron = "%" + filtro.trim() + "%";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        }
        return lista;
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM productos WHERE UPPER(codigo) = UPPER(?)";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int contarActivosPorTipo(String tipoProducto, String excluirCodigo) throws SQLException {
        String sql = excluirCodigo == null
                ? "SELECT COUNT(*) FROM productos WHERE tipo_producto = ? AND estado <> 'DESCONTINUADO'"
                : "SELECT COUNT(*) FROM productos WHERE tipo_producto = ? AND estado <> 'DESCONTINUADO' AND UPPER(codigo) <> UPPER(?)";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoProducto);
            if (excluirCodigo != null) {
                ps.setString(2, excluirCodigo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void guardar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (" +
                "codigo, tipo_producto, nombre, marca_franquicia, precio_base, stock, estado, id_proveedor, " +
                "plataforma, clasificacion, rareza, edicion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, obtenerTipo(p));
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getMarcaOFranquicia());
            ps.setDouble(5, p.getPrecioBase());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getEstado().name());
            ps.setInt(8, p.getProveedor().getIdProveedor());

            if (p instanceof Videojuego vg) {
                ps.setString(9, vg.getPlataforma().name());
                ps.setString(10, vg.getClasificacion().name());
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.VARCHAR);
            } else if (p instanceof CartaColeccionable cc) {
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setString(11, cc.getRareza().name());
                ps.setString(12, cc.getEdicion().name());
            } else {
                throw new IllegalArgumentException("Tipo de producto no soportado");
            }

            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET " +
                "nombre = ?, marca_franquicia = ?, precio_base = ?, stock = ?, estado = ?, id_proveedor = ?, " +
                "plataforma = ?, clasificacion = ?, rareza = ?, edicion = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarcaOFranquicia());
            ps.setDouble(3, p.getPrecioBase());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getEstado().name());
            ps.setInt(6, p.getProveedor().getIdProveedor());

            if (p instanceof Videojuego vg) {
                ps.setString(7, vg.getPlataforma().name());
                ps.setString(8, vg.getClasificacion().name());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (p instanceof CartaColeccionable cc) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, cc.getRareza().name());
                ps.setString(10, cc.getEdicion().name());
            } else {
                throw new IllegalArgumentException("Tipo de producto no soportado");
            }

            ps.setString(11, p.getCodigo());
            ps.executeUpdate();
        }
    }

    public void actualizarStockYEstado(String codigo, int nuevoStock, EstadoProducto nuevoEstado) throws SQLException {
        String sql = "UPDATE productos SET stock = ?, estado = ? WHERE codigo = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setString(2, nuevoEstado.name());
            ps.setString(3, codigo);
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM productos WHERE codigo = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    private String obtenerTipo(Producto p) {
        if (p instanceof Videojuego) {
            return "VIDEOJUEGO";
        }
        if (p instanceof CartaColeccionable) {
            return "CARTA";
        }
        throw new IllegalArgumentException("Tipo de producto no soportado");
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Proveedor prov = new Proveedor();
        prov.setIdProveedor(rs.getInt("id_proveedor"));
        prov.setRut(rs.getString("rut"));
        prov.setNombreEmpresa(rs.getString("nombre_empresa"));
        prov.setTelefono(rs.getString("telefono"));
        prov.setCorreo(rs.getString("correo"));

        String tipo = rs.getString("tipo_producto");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca_franquicia");
        double precioBase = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");
        EstadoProducto estado = EstadoProducto.valueOf(rs.getString("estado"));

        if ("VIDEOJUEGO".equals(tipo)) {
            Plataforma plataforma = Plataforma.valueOf(rs.getString("plataforma"));
            Clasificacion clasificacion = Clasificacion.valueOf(rs.getString("clasificacion"));
            return new Videojuego(codigo, nombre, marca, precioBase, stock, estado, prov, plataforma, clasificacion);
        }

        if ("CARTA".equals(tipo)) {
            RarezaCarta rareza = RarezaCarta.valueOf(rs.getString("rareza"));
            EdicionCarta edicion = EdicionCarta.valueOf(rs.getString("edicion"));
            return new CartaColeccionable(codigo, nombre, marca, precioBase, stock, estado, prov, rareza, edicion);
        }

        throw new SQLException("Tipo de producto desconocido en BDD: " + tipo);
    }
}