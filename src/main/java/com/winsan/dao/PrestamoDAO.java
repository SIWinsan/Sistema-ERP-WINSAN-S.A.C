package com.winsan.dao;

import com.winsan.model.Prestamo;
import com.winsan.model.Trabajador;
import com.winsan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad Prestamo.
 * Maneja todas las operaciones CRUD relacionadas con los préstamos.
 */
public class PrestamoDAO {
    private DatabaseConnection dbConnection;

    public PrestamoDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo préstamo en la base de datos.
     * @param prestamo Objeto Prestamo a insertar
     * @return ID del préstamo insertado, -1 si hay error
     */
    public int insertar(Prestamo prestamo) {
        String sql = "INSERT INTO Prestamo (id_trabajador, fecha_prestamo, monto_total, monto_pagado, " +
                     "cuotas, cuotas_pagadas, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, prestamo.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(prestamo.getFechaPrestamo()));
            stmt.setBigDecimal(3, prestamo.getMontoTotal());
            stmt.setBigDecimal(4, prestamo.getMontoPagado());
            stmt.setInt(5, prestamo.getCuotas());
            stmt.setInt(6, prestamo.getCuotasPagadas());
            stmt.setString(7, prestamo.getEstado());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        prestamo.setIdPrestamo(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar préstamo: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca un préstamo por su ID.
     * @param id ID del préstamo
     * @return Objeto Prestamo o null si no se encuentra
     */
    public Prestamo buscarPorId(int id) {
        String sql = "SELECT * FROM Prestamo WHERE id_prestamo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar préstamo por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todos los préstamos de un trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de préstamos del trabajador
     */
    public List<Prestamo> obtenerPorTrabajador(int idTrabajador) {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM Prestamo WHERE id_trabajador = ? ORDER BY fecha_prestamo DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener préstamos por trabajador: " + e.getMessage());
        }
        return prestamos;
    }

    /**
     * Obtiene préstamos activos (pendientes) de un trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de préstamos activos del trabajador
     */
    public List<Prestamo> obtenerActivosPorTrabajador(int idTrabajador) {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM Prestamo WHERE id_trabajador = ? AND estado = ? " +
                     "ORDER BY fecha_prestamo DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setString(2, Prestamo.ESTADO_PENDIENTE);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener préstamos activos por trabajador: " + e.getMessage());
        }
        return prestamos;
    }

    /**
     * Obtiene todos los préstamos activos.
     * @return Lista de todos los préstamos activos
     */
    public List<Prestamo> obtenerTodosActivos() {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM Prestamo WHERE estado = ? ORDER BY fecha_prestamo DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, Prestamo.ESTADO_PENDIENTE);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los préstamos activos: " + e.getMessage());
        }
        return prestamos;
    }

    /**
     * Obtiene todos los préstamos.
     * @return Lista de todos los préstamos
     */
    public List<Prestamo> obtenerTodos() {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM Prestamo ORDER BY fecha_prestamo DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                prestamos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los préstamos: " + e.getMessage());
        }
        return prestamos;
    }

    /**
     * Actualiza un préstamo existente.
     * @param prestamo Objeto Prestamo con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizar(Prestamo prestamo) {
        String sql = "UPDATE Prestamo SET id_trabajador = ?, fecha_prestamo = ?, monto_total = ?, " +
                     "monto_pagado = ?, cuotas = ?, cuotas_pagadas = ?, estado = ? WHERE id_prestamo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, prestamo.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(prestamo.getFechaPrestamo()));
            stmt.setBigDecimal(3, prestamo.getMontoTotal());
            stmt.setBigDecimal(4, prestamo.getMontoPagado());
            stmt.setInt(5, prestamo.getCuotas());
            stmt.setInt(6, prestamo.getCuotasPagadas());
            stmt.setString(7, prestamo.getEstado());
            stmt.setInt(8, prestamo.getIdPrestamo());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar préstamo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Registra el pago de una cuota de préstamo.
     * @param idPrestamo ID del préstamo
     * @param montoCuota Monto de la cuota pagada
     * @return true si el registro fue exitoso
     */
    public boolean registrarPagoCuota(int idPrestamo, java.math.BigDecimal montoCuota) {
        Prestamo prestamo = buscarPorId(idPrestamo);
        if (prestamo == null) {
            return false;
        }
        
        // Actualizar monto pagado y cuotas pagadas
        prestamo.setMontoPagado(prestamo.getMontoPagado().add(montoCuota));
        prestamo.setCuotasPagadas(prestamo.getCuotasPagadas() + 1);
        
        // Verificar si el préstamo está completamente pagado
        if (prestamo.getCuotasPagadas() >= prestamo.getCuotas() || 
            prestamo.getMontoPagado().compareTo(prestamo.getMontoTotal()) >= 0) {
            prestamo.setEstado(Prestamo.ESTADO_PAGADO);
        }
        
        return actualizar(prestamo);
    }

  
    public Prestamo obtenerDetalle(int idPrestamo) throws SQLException {

    String sql = "SELECT p.*,  t.id_trabajador, t.nombres, t.apellidos   FROM prestamo p JOIN trabajador t ON p.id_trabajador = t.id_trabajador WHERE p.id_prestamo = ? ";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idPrestamo);

        try (ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                // 👤 Trabajador
                Trabajador t = new Trabajador();
                t.setIdTrabajador(rs.getInt("id_trabajador"));
                t.setNombres(rs.getString("nombres"));
                t.setApellidos(rs.getString("apellidos"));

                Prestamo p = new Prestamo();
                p.setIdPrestamo(rs.getInt("id_prestamo"));
                p.setFechaPrestamo(rs.getDate("fecha_prestamo").toLocalDate());
                p.setMontoTotal(rs.getBigDecimal("monto_total"));
                p.setMontoPagado(rs.getBigDecimal("monto_pagado"));
                p.setCuotas(rs.getInt("cuotas"));
                p.setCuotasPagadas(rs.getInt("cuotas_pagadas"));
                p.setEstado(rs.getString("estado"));

                // 🔗 RELACIÓN CLAVE
                p.setTrabajador(t);

                return p;
            }
        }
    }

    return null;
}

    
    /**
     * Elimina un préstamo por su ID.
     * @param id ID del préstamo a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Prestamo WHERE id_prestamo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar préstamo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mapea un ResultSet a un objeto Prestamo.
     * @param rs ResultSet de la consulta
     * @return Objeto Prestamo
     * @throws SQLException Si hay error al acceder a los datos
     */
    private Prestamo mapearResultSet(ResultSet rs) throws SQLException {
        Prestamo prestamo = new Prestamo();
        prestamo.setIdPrestamo(rs.getInt("id_prestamo"));
        prestamo.setIdTrabajador(rs.getInt("id_trabajador"));
        prestamo.setFechaPrestamo(rs.getDate("fecha_prestamo").toLocalDate());
        prestamo.setMontoTotal(rs.getBigDecimal("monto_total"));
        prestamo.setMontoPagado(rs.getBigDecimal("monto_pagado"));
        prestamo.setCuotas(rs.getInt("cuotas"));
        prestamo.setCuotasPagadas(rs.getInt("cuotas_pagadas"));
        prestamo.setEstado(rs.getString("estado"));
        return prestamo;
    }
    
    
    
}