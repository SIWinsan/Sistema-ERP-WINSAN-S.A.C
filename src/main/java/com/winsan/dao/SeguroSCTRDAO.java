package com.winsan.dao;

import com.winsan.model.SeguroSCTR;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de Seguros SCTR en la base de datos.
 */
public class SeguroSCTRDAO {
    private DatabaseConnection dbConnection;

    public SeguroSCTRDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo Seguro SCTR.
     */
    public int insertar(SeguroSCTR seguro) {
        String sql = "INSERT INTO SeguroSCTR (id_trabajador, tipo_sctr, fecha_inicio, fecha_fin, estado) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, seguro.getIdTrabajador());
            stmt.setString(2, seguro.getTipoSctr());
            stmt.setDate(3, Date.valueOf(seguro.getFechaInicio()));
            stmt.setDate(4, seguro.getFechaFin() != null ? Date.valueOf(seguro.getFechaFin()) : null);
            stmt.setString(5, seguro.getEstado());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar Seguro SCTR: " + e.getMessage());
        }
        return -1;
    }
    
    public boolean yaExistePorTrabajadorSCTR(int id_trabajador) throws SQLException{
        
        Logger.titulo("Validando si existe seguro del trabajador " + id_trabajador +" en el metodo DAO SeguroSCTR");
        
        String sql = "SELECT COUNT(*) FROM segurosctr WHERE id_trabajador = ? AND estado = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id_trabajador);
            stmt.setString(2, "Activo");
            
            try(ResultSet rs = stmt.executeQuery()){
                
                if(rs.next()){
                
                int count = rs.getInt(1);
                if(count>0){
                    Logger.error("Seguro ya existente");
                    Logger.titulo("ID de trabajador existente: " + id_trabajador);
                    Logger.separador();
                    return false;
                    
                }else{
                    Logger.ok("Seguro no existente, generando un nuevo seguro...");
                    return true;
                }
                }
                
            }
        }catch(SQLException e){
            Logger.error("Error al validar seguro existente del trabajador | id_trabajador = " + id_trabajador);
            Logger.error("Error " + e.getMessage());
            Logger.separador();
        }
        return false;
    }
    /** 
     * Busca Seguro SCTR por ID.
     */
    public SeguroSCTR buscarPorId(int id) {
        String sql = "SELECT * FROM SeguroSCTR WHERE id_seguro_sctr = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar Seguro SCTR por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene Seguros SCTR por trabajador.
     */
    public List<SeguroSCTR> obtenerPorTrabajador(int idTrabajador) {
        List<SeguroSCTR> seguros = new ArrayList<>();
        String sql = "SELECT * FROM SeguroSCTR WHERE id_trabajador = ? ORDER BY fecha_inicio DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    seguros.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener Seguros SCTR por trabajador: " + e.getMessage());
        }
        return seguros;
    }

    /**
     * Obtiene Seguros SCTR activos.
     */
    public List<SeguroSCTR> obtenerActivos() {
        List<SeguroSCTR> seguros = new ArrayList<>();
        String sql = "SELECT * FROM SeguroSCTR WHERE estado = 'Activo' ORDER BY id_seguro_sctr DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                seguros.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener Seguros SCTR activos: " + e.getMessage());
        }
        return seguros;
    }

    /**
     * Obtiene Seguros SCTR próximos a vencer.
     */
    public List<SeguroSCTR> obtenerProximosAVencer() {
        List<SeguroSCTR> seguros = new ArrayList<>();
        String sql = "SELECT * FROM SeguroSCTR WHERE fecha_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                     "AND estado = 'Activo' ORDER BY fecha_fin ASC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                seguros.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener Seguros SCTR próximos a vencer: " + e.getMessage());
        }
        return seguros;
    }

    /**
     * Actualiza un Seguro SCTR.
     */
    public boolean actualizar(SeguroSCTR seguro) {
        String sql = "UPDATE SeguroSCTR SET id_trabajador = ?, tipo_sctr = ?, fecha_inicio = ?, " +
                     "fecha_fin = ?, estado = ? WHERE id_seguro_sctr = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, seguro.getIdTrabajador());
            stmt.setString(2, seguro.getTipoSctr());
            stmt.setDate(3, Date.valueOf(seguro.getFechaInicio()));
            stmt.setDate(4, seguro.getFechaFin() != null ? Date.valueOf(seguro.getFechaFin()) : null);
            stmt.setString(5, seguro.getEstado());
            stmt.setInt(6, seguro.getIdSeguroSctr());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar Seguro SCTR: " + e.getMessage());
            return false;
        }
    }
    
   public boolean ActualizarEstado(int id_seguroSCRTD, String estado) throws SQLException{
       String sql = "UPDATE segurosctr SET estado = ? WHERE id_seguro_sctr = ?";
       try(Connection conn = dbConnection.getConnection()){
           PreparedStatement stmt = conn.prepareStatement(sql);
           stmt.setString(1, estado);
           stmt.setInt(2, id_seguroSCRTD);
           
           return stmt.executeUpdate()>0;
           
       }catch(SQLException e){
           Logger.error("Error al actualizar el estado del seguro del trabajador");
           Logger.titulo("Datos de la actualización fallida");
           Logger.info("Id de seguro scrt: " + id_seguroSCRTD);
           Logger.info("Error al cambiar el estado a: " + estado);
           Logger.error("Error: " +e.getMessage());
       }
       return false;
   }

    /**
     * Elimina un Seguro SCTR.
     */ 
    public boolean eliminar(int id) {
        String sql = "DELETE FROM SeguroSCTR WHERE id_seguro_sctr = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar Seguro SCTR: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mapea ResultSet a objeto SeguroSCTR.
     */
    private SeguroSCTR mapearResultSet(ResultSet rs) throws SQLException {
        SeguroSCTR seguro = new SeguroSCTR();
        seguro.setIdSeguroSctr(rs.getInt("id_seguro_sctr"));
        seguro.setIdTrabajador(rs.getInt("id_trabajador"));
        seguro.setTipoSctr(rs.getString("tipo_sctr"));
        seguro.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        
        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null) {
            seguro.setFechaFin(fechaFin.toLocalDate());
        }
        
        seguro.setEstado(rs.getString("estado"));
        return seguro;
    }
    
            /**
 * Obtiene todos los Seguros SCTR.
 */
    
    public boolean estaVencidoAc (int id_segurosrct) throws SQLException{
        
        String sql = "UPDATE segurosctr SET estado = ? WHERE id_seguro_sctr = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, "Vencido");
            stmt.setInt(2, id_segurosrct);
            
            return stmt.executeUpdate() > 0;
        }catch(SQLException e ){
            System.out.println("Error al actualizar la el estado del seguro SCRT: " + e.getMessage());
        }
        return false;
    }
    
    
public List<SeguroSCTR> listarTodos() {
    List<SeguroSCTR> seguros = new ArrayList<>();
    String sql = "SELECT * FROM SeguroSCTR ORDER BY id_seguro_sctr DESC";
    
    try (Connection conn = dbConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        while (rs.next()) {
            seguros.add(mapearResultSet(rs));
        }
    } catch (SQLException e) {
        System.err.println("Error al listar todos los Seguros SCTR: " + e.getMessage());
    }
    return seguros;
}
}