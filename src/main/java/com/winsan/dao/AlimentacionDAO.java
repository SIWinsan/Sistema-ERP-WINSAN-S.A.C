package com.winsan.dao;

import com.winsan.model.Alimentacion;
import com.winsan.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad Alimentacion.
 * Maneja todas las operaciones CRUD relacionadas con registros de alimentación.
 */
public class AlimentacionDAO {
    private DatabaseConnection dbConnection;

    public AlimentacionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo registro de alimentación en la base de datos.
     * @param alimentacion Objeto Alimentacion a insertar
     * @return ID del registro insertado, -1 si hay error
     */
    public int insertar(Alimentacion alimentacion) {
        String sql = "INSERT INTO alimentacion (id_trabajador, fecha, tipo_comida, proveedor, costo) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, alimentacion.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(alimentacion.getFecha()));
            stmt.setString(3, alimentacion.getTipoComida());
            stmt.setString(4, alimentacion.getProveedor());
            stmt.setBigDecimal(5, alimentacion.getCosto());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        alimentacion.setIdAlimentacion(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar registro de alimentación: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Obtiene todos los registros de alimentación.
     * @return Lista de registros de alimentación
     */
    public List<Alimentacion> obtenerTodos() {
        List<Alimentacion> registros = new ArrayList<>();
        String sql = "SELECT * FROM alimentacion ORDER BY fecha DESC, id_trabajador";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                registros.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los registros de alimentación: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Obtiene registros de alimentación por ID de trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de registros del trabajador
     */
    public List<Alimentacion> obtenerPorTrabajador(int idTrabajador) {
        List<Alimentacion> registros = new ArrayList<>();
        String sql = "SELECT * FROM alimentacion WHERE id_trabajador = ? ORDER BY fecha DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    registros.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener registros por trabajador: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Obtiene registros de alimentación por rango de fechas.
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de registros en el rango de fechas
     */
    public List<Alimentacion> obtenerPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Alimentacion> registros = new ArrayList<>();
        String sql = "SELECT * FROM alimentacion WHERE fecha BETWEEN ? AND ? ORDER BY fecha DESC, id_trabajador";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fechaInicio));
            stmt.setDate(2, Date.valueOf(fechaFin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    registros.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener registros por rango de fechas: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Obtiene el costo total de alimentación por trabajador en un rango de fechas.
     * @param idTrabajador ID del trabajador
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Costo total o 0 si no hay registros
     */
    public double obtenerCostoTotalPorTrabajador(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        String sql = "SELECT SUM(costo) as total FROM alimentacion " +
                     "WHERE id_trabajador = ? AND fecha BETWEEN ? AND ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setDate(2, Date.valueOf(fechaInicio));
            stmt.setDate(3, Date.valueOf(fechaFin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener costo total por trabajador: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Verifica si ya existe un registro para el mismo trabajador, fecha y tipo de comida.
     * @param idTrabajador ID del trabajador
     * @param fecha Fecha del registro
     * @param tipoComida Tipo de comida
     * @return true si ya existe un registro
     */
    public boolean existeRegistro(int idTrabajador, LocalDate fecha, String tipoComida) {
        String sql = "SELECT COUNT(*) as count FROM alimentacion " +
                     "WHERE id_trabajador = ? AND fecha = ? AND tipo_comida = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setDate(2, Date.valueOf(fecha));
            stmt.setString(3, tipoComida);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de registro: " + e.getMessage());
        }
        return false;
    }

    /**
     * Mapea un ResultSet a un objeto Alimentacion.
     * @param rs ResultSet de la consulta
     * @return Objeto Alimentacion
     * @throws SQLException Si hay error al acceder a los datos
     */
    private Alimentacion mapearResultSet(ResultSet rs) throws SQLException {
        Alimentacion alimentacion = new Alimentacion();
        alimentacion.setIdAlimentacion(rs.getInt("id_alimentacion"));
        alimentacion.setIdTrabajador(rs.getInt("id_trabajador"));
        alimentacion.setFecha(rs.getDate("fecha").toLocalDate());
        alimentacion.setTipoComida(rs.getString("tipo_comida"));
        alimentacion.setProveedor(rs.getString("proveedor"));
        alimentacion.setCosto(rs.getBigDecimal("costo"));
        return alimentacion;
    }
}