package org.example.examen.repository;

import org.example.examen.database.ConexionBDD;
import org.example.examen.model.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorRepository {

    public List<Proveedor> listarTodos() throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT id_proveedor, rut, nombre_empresa, telefono, correo FROM proveedores ORDER BY id_proveedor";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor p = new Proveedor();
                p.setIdProveedor(rs.getInt("id_proveedor"));
                p.setRut(rs.getString("rut"));
                p.setNombreEmpresa(rs.getString("nombre_empresa"));
                p.setTelefono(rs.getString("telefono"));
                p.setCorreo(rs.getString("correo"));
                lista.add(p);
            }
        }
        return lista;
    }

    public Proveedor buscarPorId(int idProveedor) throws SQLException {
        String sql = "SELECT id_proveedor, rut, nombre_empresa, telefono, correo FROM proveedores WHERE id_proveedor = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Proveedor p = new Proveedor();
                    p.setIdProveedor(rs.getInt("id_proveedor"));
                    p.setRut(rs.getString("rut"));
                    p.setNombreEmpresa(rs.getString("nombre_empresa"));
                    p.setTelefono(rs.getString("telefono"));
                    p.setCorreo(rs.getString("correo"));
                    return p;
                }
            }
        }
        return null;
    }

    public boolean existeRut(String rut, Integer excluirId) throws SQLException {
        String sql = excluirId == null
                ? "SELECT 1 FROM proveedores WHERE rut = ?"
                : "SELECT 1 FROM proveedores WHERE rut = ? AND id_proveedor <> ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            if (excluirId != null) {
                ps.setInt(2, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void guardar(Proveedor p) throws SQLException {
        String sql = "INSERT INTO proveedores (rut, nombre_empresa, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombreEmpresa());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getCorreo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Proveedor p) throws SQLException {
        String sql = "UPDATE proveedores SET rut = ?, nombre_empresa = ?, telefono = ?, correo = ? WHERE id_proveedor = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombreEmpresa());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getCorreo());
            ps.setInt(5, p.getIdProveedor());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProveedor) throws SQLException {
        String sql = "DELETE FROM proveedores WHERE id_proveedor = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);
            ps.executeUpdate();
        }
    }

    public int contarProductosAsociados(int idProveedor) throws SQLException {
        String sql = "SELECT COUNT(*) FROM productos WHERE id_proveedor = ?";

        try (Connection conn = ConexionBDD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}