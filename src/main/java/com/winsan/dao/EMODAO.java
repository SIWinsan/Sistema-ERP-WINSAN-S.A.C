package com.winsan.dao;

import com.winsan.model.EMO;
import com.winsan.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad EMO.
 * Maneja todas las operaciones CRUD relacionadas con exámenes médicos.
 */
public class EMODAO {
    private DatabaseConnection dbConnection;

    public EMODAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo EMO en la base de datos.
     * @param emo Objeto EMO a insertar
     * @return ID del EMO insertado, -1 si hay error
     */
    public int insertarEMO(EMO emo) {
        String sql = "INSERT INTO emo (id_trabajador, fecha_examen, fecha_vencimiento, estado, restricciones) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, emo.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(emo.getFechaExamen()));
            stmt.setDate(3, Date.valueOf(emo.getFechaVencimiento()));
            stmt.setString(4, emo.getEstado());
            stmt.setString(5, emo.getRestricciones());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        emo.setIdEmo(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar EMO: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca un EMO por su ID.
     * @param id ID del EMO
     * @return Objeto EMO o null si no se encuentra
     */
    public EMO buscarPorId(int id) {
        String sql = "SELECT * FROM emo WHERE id_emo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar EMO por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca EMOs por ID de trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de EMOs del trabajador
     */
    public List<EMO> buscarPorIdTrabajador(int idTrabajador) {
        List<EMO> emos = new ArrayList<>();
        String sql = "SELECT * FROM emo WHERE id_trabajador = ? ORDER BY fecha_examen DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar EMOs por ID de trabajador: " + e.getMessage());
        }
        return emos;
    }

    /**
     * Obtiene todos los EMOs.
     * @return Lista de todos los EMOs
     */
    public List<EMO> obtenerTodos() {
        List<EMO> emos = new ArrayList<>();
        String sql = "SELECT * FROM emo ORDER BY fecha_vencimiento DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                emos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los EMOs: " + e.getMessage());
        }
        return emos;
    }

    /**
     * Obtiene EMOs próximos a vencer (≤ 30 días).
     * @return Lista de EMOs próximos a vencer
     */
    public List<EMO> obtenerProximosAVencer() {
        List<EMO> emos = new ArrayList<>();
        String sql = "SELECT * FROM emo WHERE fecha_vencimiento BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                     "ORDER BY fecha_vencimiento ASC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                emos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener EMOs próximos a vencer: " + e.getMessage());
        }
        return emos;
    }

    /**
     * Obtiene EMOs vencidos.
     * @return Lista de EMOs vencidos
     */
    public List<EMO> obtenerVencidos() {
        List<EMO> emos = new ArrayList<>();
        String sql = "SELECT * FROM emo WHERE fecha_vencimiento < CURDATE() ORDER BY fecha_vencimiento DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                emos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener EMOs vencidos: " + e.getMessage());
        }
        return emos;
    }

    /**
     * Actualiza un EMO existente.
     * @param emo Objeto EMO con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarEMO(EMO emo) {
        String sql = "UPDATE emo SET id_trabajador = ?, fecha_examen = ?, fecha_vencimiento = ?, " +
                     "estado = ?, restricciones = ? WHERE id_emo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, emo.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(emo.getFechaExamen()));
            stmt.setDate(3, Date.valueOf(emo.getFechaVencimiento()));
            stmt.setString(4, emo.getEstado());
            stmt.setString(5, emo.getRestricciones());
            stmt.setInt(6, emo.getIdEmo());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar EMO: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza solo el estado de un EMO.
     * @param idEmo ID del EMO
     * @param estado Nuevo estado
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarEstado(int idEmo, String estado) {
        String sql = "UPDATE emo SET estado = ? WHERE id_emo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, estado);
            stmt.setInt(2, idEmo);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado del EMO: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un EMO por su ID.
     * @param id ID del EMO a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminarEMO(int id) {
        String sql = "DELETE FROM emo WHERE id_emo = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar EMO: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mapea un ResultSet a un objeto EMO.
     * @param rs ResultSet de la consulta
     * @return Objeto EMO
     * @throws SQLException Si hay error al acceder a los datos
     */
    private EMO mapearResultSet(ResultSet rs) throws SQLException {
        EMO emo = new EMO();
        emo.setIdEmo(rs.getInt("id_emo"));
        emo.setIdTrabajador(rs.getInt("id_trabajador"));
        emo.setFechaExamen(rs.getDate("fecha_examen").toLocalDate());
        emo.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
        emo.setEstado(rs.getString("estado"));
        emo.setRestricciones(rs.getString("restricciones"));
        return emo;
    }
}