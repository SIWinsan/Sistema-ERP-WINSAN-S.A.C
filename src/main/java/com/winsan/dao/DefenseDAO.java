package com.winsan.dao;

import com.winsan.model.Defense;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DefenseDAO {

    private DatabaseConnection dbConnection;

    public DefenseDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /* =====================================
       INSERTAR
       ===================================== */
    public int insertar(Defense defense) {

        String sql = "INSERT INTO DEFENSE "
                + "(id_trabajador, nombre_trabajador, apellidos_trabajador, "
                + "dni, cargo, observaciones, delito_proceso, "
                + "fecha_solicitud, fecha_respuesta) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, defense.getIdTrabajador());
            stmt.setString(2, defense.getNombreTrabajador());
            stmt.setString(3, defense.getApellidosTrabajador());
            stmt.setString(4, defense.getDni());
            stmt.setString(5, defense.getCargo());
            stmt.setString(6, defense.getObservaciones());
            stmt.setString(7, defense.getDelitoProceso());

            if (defense.getFechaSolicitud() != null) {
                stmt.setDate(8, Date.valueOf(defense.getFechaSolicitud()));
            } else {
                stmt.setNull(8, Types.DATE);
            }

            if (defense.getFechaRespuesta() != null) {
                stmt.setDate(9, Date.valueOf(defense.getFechaRespuesta()));
            } else {
                stmt.setNull(9, Types.DATE);
            }

            int affectedRow = stmt.executeUpdate();

            if (affectedRow > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException ex) {
            Logger.error("Error al registrar el defense: " + ex.getMessage());
        }

        return -1;
    }

    /* =====================================
       ACTUALIZAR
       ===================================== */
    public boolean actualizar(Defense defense) {

        String sql = "UPDATE DEFENSE SET "
                + "id_trabajador = ?, "
                + "nombre_trabajador = ?, "
                + "apellidos_trabajador = ?, "
                + "dni = ?, "
                + "cargo = ?, "
                + "observaciones = ?, "
                + "delito_proceso = ?, "
                + "fecha_solicitud = ?, "
                + "fecha_respuesta = ? "
                + "WHERE id_defense = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, defense.getIdTrabajador());
            stmt.setString(2, defense.getNombreTrabajador());
            stmt.setString(3, defense.getApellidosTrabajador());
            stmt.setString(4, defense.getDni());
            stmt.setString(5, defense.getCargo());
            stmt.setString(6, defense.getObservaciones());
            stmt.setString(7, defense.getDelitoProceso());

            if (defense.getFechaSolicitud() != null) {
                stmt.setDate(8, Date.valueOf(defense.getFechaSolicitud()));
            } else {
                stmt.setNull(8, Types.DATE);
            }

            if (defense.getFechaRespuesta() != null) {
                stmt.setDate(9, Date.valueOf(defense.getFechaRespuesta()));
            } else {
                stmt.setNull(9, Types.DATE);
            }

            stmt.setInt(10, defense.getIdDefense());

            return stmt.executeUpdate() > 0;

        } catch (SQLException ex) {
            Logger.error("Error al actualizar defense: " + ex.getMessage());
            return false;
        }
    }

    /* =====================================
       ELIMINAR
       ===================================== */
    public boolean eliminar(int id) {

        String sql = "DELETE FROM DEFENSE WHERE id_defense = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException ex) {
            Logger.error("Error al eliminar defense: " + ex.getMessage());
            return false;
        }
    }

    /* =====================================
       BUSCAR POR ID
       ===================================== */
    public Defense buscarPorId(int id) {

        String sql = "SELECT * FROM DEFENSE WHERE id_defense = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }

        } catch (SQLException ex) {
            Logger.error("Error al buscar defense por ID: " + ex.getMessage());
        }

        return null;
    }

    /* =====================================
       OBTENER TODOS
       ===================================== */
    public List<Defense> obtenerTodos() {

        List<Defense> lista = new ArrayList<>();
        String sql = "SELECT * FROM DEFENSE ORDER BY fecha_solicitud DESC";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {  

            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }

        } catch (SQLException ex) {
            Logger.error("Error al obtener defenses: " + ex.getMessage());
        }

        return lista;
    }

    /* =====================================
       OBTENER POR TRABAJADOR
       ===================================== */
    public List<Defense> obtenerPorTrabajador(int idTrabajador) {

        List<Defense> lista = new ArrayList<>();
        String sql = "SELECT * FROM DEFENSE WHERE id_trabajador = ? ORDER BY fecha_solicitud DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTrabajador);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResultSet(rs));
                }
            }

        } catch (SQLException ex) {
            Logger.error("Error al obtener defenses por trabajador: " + ex.getMessage());
        }

        return lista;
    }
 
    /* =====================================
       MAPEAR RESULTSET
       ===================================== */
    private Defense mapearResultSet(ResultSet rs) throws SQLException {

        Defense defense = new Defense();

        defense.setIdDefense(rs.getInt("id_defense"));
        defense.setIdTrabajador(rs.getInt("id_trabajador"));
        defense.setNombreTrabajador(rs.getString("nombre_trabajador"));
        defense.setApellidosTrabajador(rs.getString("apellidos_trabajador"));
        defense.setDni(rs.getString("dni"));
        defense.setCargo(rs.getString("cargo"));
        defense.setObservaciones(rs.getString("observaciones"));
        defense.setDelitoProceso(rs.getString("delito_proceso"));

        Date fechaSolicitud = rs.getDate("fecha_solicitud");
        if (fechaSolicitud != null) {
            defense.setFechaSolicitud(fechaSolicitud.toLocalDate());
        }

        Date fechaRespuesta = rs.getDate("fecha_respuesta");
        if (fechaRespuesta != null) {
            defense.setFechaRespuesta(fechaRespuesta.toLocalDate());
        }

        return defense;
    }
}