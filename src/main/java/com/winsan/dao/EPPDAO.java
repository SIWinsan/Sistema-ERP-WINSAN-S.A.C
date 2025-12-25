package com.winsan.dao;

import com.winsan.model.EPP;
import com.winsan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad EPP. Maneja todas las
 * operaciones CRUD relacionadas con equipos de protección personal.
 */
public class EPPDAO {

    private DatabaseConnection dbConnection;

    public EPPDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo EPP en la base de datos.
     *
     * @param epp Objeto EPP a insertar
     * @return ID del EPP insertado, -1 si hay error
     */
    public int insertar(EPP epp) {
        String sql = "INSERT INTO EPP (nombre, descripcion, stock_total, stock_disponible, unidad_medida) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, epp.getNombre());
            stmt.setString(2, epp.getDescripcion());
            stmt.setInt(3, epp.getStockTotal());
            stmt.setInt(4, epp.getStockDisponible());
            stmt.setString(5, epp.getUnidadMedida());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        epp.setIdEpp(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar EPP: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca un EPP por su ID.
     *
     * @param id ID del EPP
     * @return Objeto EPP o null si no se encuentra
     */
    public EPP buscarPorId(int id) {
        String sql = "SELECT * FROM EPP WHERE id_epp = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar EPP por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca EPPs por nombre.
     *
     * @param nombre Nombre del EPP (búsqueda parcial)
     * @return Lista de EPPs que coinciden con el nombre
     */
    public List<EPP> buscarPorNombre(String nombre) {
        List<EPP> epps = new ArrayList<>();
        String sql = "SELECT * FROM EPP WHERE nombre LIKE ? ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombre + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    epps.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar EPP por nombre: " + e.getMessage());
        }
        return epps;
    }

    /**
     * Obtiene todos los EPPs.
     *
     * @return Lista de EPPs
     */
    public List<EPP> obtenerTodos() {
        System.out.println("Ejecutando consulta obtenerTodos...");
        List<EPP> epps = new ArrayList<>();
        String sql = "SELECT * FROM EPP ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Consulta ejecutada, procesando resultados...");
            while (rs.next()) {
                EPP epp = mapearResultSet(rs);
                epps.add(epp);
                System.out.println("EPP leído: " + epp.getNombre());
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los EPPs: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("Total EPPs retornados: " + epps.size());
        return epps;
    }

    /**
     * Obtiene EPPs con stock disponible.
     *
     * @return Lista de EPPs con stock disponible
     */
    public List<EPP> obtenerConStockDisponible() {
        List<EPP> epps = new ArrayList<>();
        String sql = "SELECT * FROM EPP WHERE stock_disponible > 0 ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                epps.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener EPPs con stock disponible: " + e.getMessage());
            e.printStackTrace();
        }
        return epps;
    }

    /**
     * Obtiene EPPs con stock bajo (menos del 10% del stock total).
     *
     * @return Lista de EPPs con stock bajo
     */
    public List<EPP> obtenerConStockBajo() {
        List<EPP> epps = new ArrayList<>();
        String sql = "SELECT * FROM EPP WHERE stock_disponible < (stock_total * 0.1) ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                epps.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener EPPs con stock bajo: " + e.getMessage());
        }
        return epps;
    }

    /**
     * Actualiza un EPP existente.
     *
     * @param epp Objeto EPP con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizar(EPP epp) {
        String sql = "UPDATE EPP SET nombre = ?, descripcion = ?, stock_total = ?, "
                + "stock_disponible = ?, unidad_medida = ? WHERE id_epp = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, epp.getNombre());
            stmt.setString(2, epp.getDescripcion());
            stmt.setInt(3, epp.getStockTotal());
            stmt.setInt(4, epp.getStockDisponible());
            stmt.setString(5, epp.getUnidadMedida());
            stmt.setInt(6, epp.getIdEpp());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar EPP: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza solo el stock de un EPP.
     *
     * @param idEpp ID del EPP
     * @param nuevoStockDisponible Nuevo stock disponible
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarStock(int idEpp, int nuevoStockDisponible) {
        String sql = "UPDATE EPP SET stock_disponible = ? WHERE id_epp = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, nuevoStockDisponible);
            stmt.setInt(2, idEpp);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar stock del EPP: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un EPP por su ID.
     *
     * @param id ID del EPP a eliminar
     * @return true si la eliminación fue exitosa
     */
public boolean eliminar(int id) {
    String disableFK = "SET FOREIGN_KEY_CHECKS = 0";
    String deleteSql = "DELETE FROM EPP WHERE id_epp = ?";
    String enableFK = "SET FOREIGN_KEY_CHECKS = 1";
    
    try (Connection conn = dbConnection.getConnection()) {
        conn.setAutoCommit(false); // Iniciar transacción
        
        try (Statement stmt = conn.createStatement();
             PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
            
            // Deshabilitar FK checks
            stmt.execute(disableFK);
            
            // Eliminar el EPP
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            // Habilitar FK checks
            stmt.execute(enableFK);
            
            if (affectedRows > 0) {
                conn.commit(); // Confirmar cambios
                return true;
            } else {
                conn.rollback(); // No se encontró el registro
                return false;
            }
            
        } catch (SQLException e) {
            conn.rollback(); // Revertir en caso de error
            throw e; // Relanzar la excepción
        }
        
    } catch (SQLException e) {
        System.err.println("Error al eliminar EPP: " + e.getMessage());
        return false;
    }
}

    /**
     * Mapea un ResultSet a un objeto EPP.
     *
     * @param rs ResultSet de la consulta
     * @return Objeto EPP
     * @throws SQLException Si hay error al acceder a los datos
     */
    private EPP mapearResultSet(ResultSet rs) throws SQLException {
        EPP epp = new EPP();
        epp.setIdEpp(rs.getInt("id_epp"));
        epp.setNombre(rs.getString("nombre"));
        epp.setDescripcion(rs.getString("descripcion"));
        epp.setStockTotal(rs.getInt("stock_total"));
        epp.setStockDisponible(rs.getInt("stock_disponible"));
        epp.setUnidadMedida(rs.getString("unidad_medida"));
        return epp;
    }
}
