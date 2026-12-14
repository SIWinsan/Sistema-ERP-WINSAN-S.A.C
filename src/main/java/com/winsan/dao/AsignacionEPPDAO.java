package com.winsan.dao;

import com.winsan.model.AsignacionEPP;
import com.winsan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad AsignacionEPP.
 * Maneja todas las operaciones CRUD relacionadas con las asignaciones de EPP.
 */
public class AsignacionEPPDAO {
    private DatabaseConnection dbConnection;

    public AsignacionEPPDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta una nueva asignación de EPP en la base de datos.
     * @param asignacion Objeto AsignacionEPP a insertar
     * @return ID de la asignación insertada, -1 si hay error
     */
    public int insertar(AsignacionEPP asignacion) {
        String sql = "INSERT INTO AsignacionEPP (id_trabajador, id_epp, fecha_entrega, tipo_movimiento, cantidad, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, asignacion.getIdTrabajador());
            stmt.setInt(2, asignacion.getIdEpp());
            stmt.setTimestamp(3, Timestamp.valueOf(asignacion.getFechaEntrega()));
            stmt.setString(4, asignacion.getTipoMovimiento());
            stmt.setInt(5, asignacion.getCantidad());
            stmt.setString(6, asignacion.getObservaciones());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        asignacion.setIdAsignacion(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar asignación EPP: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca una asignación por su ID.
     * @param id ID de la asignación
     * @return Objeto AsignacionEPP o null si no se encuentra
     */
    public AsignacionEPP buscarPorId(int id) {
        String sql = "SELECT * FROM AsignacionEPP WHERE id_asignacion = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar asignación EPP por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todas las asignaciones de un trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de asignaciones del trabajador
     */
    public List<AsignacionEPP> obtenerPorTrabajador(int idTrabajador) {
        List<AsignacionEPP> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM AsignacionEPP WHERE id_trabajador = ? ORDER BY fecha_entrega DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asignaciones.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asignaciones por trabajador: " + e.getMessage());
        }
        return asignaciones;
    }

    /**
     * Obtiene todas las asignaciones de un EPP específico.
     * @param idEpp ID del EPP
     * @return Lista de asignaciones del EPP
     */
    public List<AsignacionEPP> obtenerPorEPP(int idEpp) {
        List<AsignacionEPP> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM AsignacionEPP WHERE id_epp = ? ORDER BY fecha_entrega DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEpp);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asignaciones.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asignaciones por EPP: " + e.getMessage());
        }
        return asignaciones;
    }

    /**
     * Obtiene asignaciones de un trabajador para un EPP específico.
     * @param idTrabajador ID del trabajador
     * @param idEpp ID del EPP
     * @return Lista de asignaciones del trabajador para el EPP
     */
    public List<AsignacionEPP> obtenerPorTrabajadorYEPP(int idTrabajador, int idEpp) {
        List<AsignacionEPP> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM AsignacionEPP WHERE id_trabajador = ? AND id_epp = ? ORDER BY fecha_entrega DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setInt(2, idEpp);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asignaciones.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asignaciones por trabajador y EPP: " + e.getMessage());
        }
        return asignaciones;
    }

    /**
     * Obtiene asignaciones por tipo de movimiento.
     * @param tipoMovimiento Tipo de movimiento (Entrega, Cambio, Devolución)
     * @return Lista de asignaciones del tipo especificado
     */
    public List<AsignacionEPP> obtenerPorTipoMovimiento(String tipoMovimiento) {
        List<AsignacionEPP> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM AsignacionEPP WHERE tipo_movimiento = ? ORDER BY fecha_entrega DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipoMovimiento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asignaciones.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asignaciones por tipo de movimiento: " + e.getMessage());
        }
        return asignaciones;
    }

    /**
     * Obtiene todas las asignaciones.
     * @return Lista de todas las asignaciones
     */
    public List<AsignacionEPP> obtenerTodas() {
        List<AsignacionEPP> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM AsignacionEPP ORDER BY fecha_entrega DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                asignaciones.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todas las asignaciones: " + e.getMessage());
        }
        return asignaciones;
    }

    /**
     * Actualiza una asignación existente.
     * @param asignacion Objeto AsignacionEPP con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizar(AsignacionEPP asignacion) {
        String sql = "UPDATE AsignacionEPP SET id_trabajador = ?, id_epp = ?, fecha_entrega = ?, " +
                     "tipo_movimiento = ?, cantidad = ?, observaciones = ? WHERE id_asignacion = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, asignacion.getIdTrabajador());
            stmt.setInt(2, asignacion.getIdEpp());
            stmt.setTimestamp(3, Timestamp.valueOf(asignacion.getFechaEntrega()));
            stmt.setString(4, asignacion.getTipoMovimiento());
            stmt.setInt(5, asignacion.getCantidad());
            stmt.setString(6, asignacion.getObservaciones());
            stmt.setInt(7, asignacion.getIdAsignacion());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar asignación EPP: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una asignación por su ID.
     * @param id ID de la asignación a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM AsignacionEPP WHERE id_asignacion = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar asignación EPP: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mapea un ResultSet a un objeto AsignacionEPP.
     * @param rs ResultSet de la consulta
     * @return Objeto AsignacionEPP
     * @throws SQLException Si hay error al acceder a los datos
     */
    private AsignacionEPP mapearResultSet(ResultSet rs) throws SQLException {
        AsignacionEPP asignacion = new AsignacionEPP();
        asignacion.setIdAsignacion(rs.getInt("id_asignacion"));
        asignacion.setIdTrabajador(rs.getInt("id_trabajador"));
        asignacion.setIdEpp(rs.getInt("id_epp"));
        asignacion.setFechaEntrega(rs.getTimestamp("fecha_entrega").toLocalDateTime());
        asignacion.setTipoMovimiento(rs.getString("tipo_movimiento"));
        asignacion.setCantidad(rs.getInt("cantidad"));
        asignacion.setObservaciones(rs.getString("observaciones"));
        return asignacion;
    }
}

