package com.winsan.dao;

import com.winsan.model.Proveedor;
import com.winsan.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {

    private DatabaseConnection dbConnection;

    public ProveedorDAO() throws SQLException {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // INSERTAR NUEVO PROVEEDOR
    public boolean insertarProveedor(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores (nombre, tipo, documento, contacto, telefono, email, direccion, estado, es_cliente) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTipo());
            stmt.setString(3, proveedor.getDocumento());
            stmt.setString(4, proveedor.getContacto());
            stmt.setString(5, proveedor.getTelefono());
            stmt.setString(6, proveedor.getEmail());
            stmt.setString(7, proveedor.getDireccion());
            stmt.setString(8, proveedor.getEstado());
            stmt.setBoolean(9, proveedor.isEsCliente());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        proveedor.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar proveedor: " + e.getMessage());
        }
        return false;
    }

    // ACTUALIZAR PROVEEDOR
    public boolean actualizarProveedor(Proveedor proveedor) {
        String sql = "UPDATE proveedores SET nombre=?, tipo=?, documento=?, contacto=?, telefono=?, "
                + "email=?, direccion=?, estado=?, es_cliente=? WHERE id=?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTipo());
            stmt.setString(3, proveedor.getDocumento());
            stmt.setString(4, proveedor.getContacto());
            stmt.setString(5, proveedor.getTelefono());
            stmt.setString(6, proveedor.getEmail());
            stmt.setString(7, proveedor.getDireccion());
            stmt.setString(8, proveedor.getEstado());
            stmt.setBoolean(9, proveedor.isEsCliente());
            stmt.setInt(10, proveedor.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar proveedor: " + e.getMessage());
        }
        return false;
    }

    // ELIMINAR PROVEEDOR
    public boolean eliminarProveedor(int id) {
        String sql = "DELETE FROM proveedores WHERE id=?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar proveedor: " + e.getMessage());
        }
        return false;
    }

    // OBTENER PROVEEDOR POR ID
    public Proveedor obtenerProveedorPorId(int id) {
        String sql = "SELECT * FROM proveedores WHERE id=?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapearProveedor(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedor: " + e.getMessage());
        }
        return null;
    }

    // OBTENER PROVEEDOR POR DOCUMENTO
    public Proveedor obtenerProveedorPorDocumento(String documento) {
        String sql = "SELECT * FROM proveedores WHERE documento=?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, documento);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapearProveedor(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedor por documento: " + e.getMessage());
        }
        return null;
    }

    // LISTAR TODOS LOS PROVEEDORES
    public List<Proveedor> listarTodosProveedores() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores: " + e.getMessage());
        }
        return proveedores;
    }

    // LISTAR PROVEEDORES POR TIPO
    public List<Proveedor> listarProveedoresPorTipo(String tipo) {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE tipo=? ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tipo);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores por tipo: " + e.getMessage());
        }
        return proveedores;
    }

    // LISTAR PROVEEDORES POR ESTADO
    public List<Proveedor> listarProveedoresPorEstado(String estado) {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE estado=? ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, estado);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores por estado: " + e.getMessage());
        }
        return proveedores;
    }

    // MÉTODO PRIVADO PARA MAPEAR RESULT SET A OBJETO PROVEEDOR
    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(rs.getInt("id"));
        proveedor.setNombre(rs.getString("nombre"));
        proveedor.setTipo(rs.getString("tipo"));
        proveedor.setDocumento(rs.getString("documento"));
        proveedor.setContacto(rs.getString("contacto"));
        proveedor.setTelefono(rs.getString("telefono"));
        proveedor.setEmail(rs.getString("email"));
        proveedor.setDireccion(rs.getString("direccion"));
        proveedor.setEstado(rs.getString("estado"));
        proveedor.setEsCliente(rs.getBoolean("es_cliente"));
        proveedor.setFechaRegistro(rs.getTimestamp("fecha_registro").toLocalDateTime());
        proveedor.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());

        return proveedor;
    }

    // VERIFICAR SI DOCUMENTO YA EXISTE (para validaciones)
    public boolean existeDocumento(String documento) {
        String sql = "SELECT COUNT(*) FROM proveedores WHERE documento=?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, documento);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar documento: " + e.getMessage());
        }
        return false;
    }
}
