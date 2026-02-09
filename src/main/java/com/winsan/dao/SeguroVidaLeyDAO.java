    package com.winsan.dao;

import com.winsan.dto.SeguroVidaLeyGeneralDTO;
import com.winsan.model.SeguroVidaLey;
import com.winsan.model.Beneficiario;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * DAO para la gestión de Seguros de Vida Ley en la base de datos.
 */
public class SeguroVidaLeyDAO {

    private DatabaseConnection dbConnection;
    private BeneficiarioDAO beneficiarioDAO;

    public SeguroVidaLeyDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.beneficiarioDAO = new BeneficiarioDAO();
    }

    /**
     * Inserta un nuevo Seguro de Vida Ley con sus beneficiarios.
     */
    public int insertar(SeguroVidaLey seguro) {
        String sql = "INSERT INTO SeguroVidaLey (id_trabajador, fecha_inicio, fecha_fin, estado) "
                + "VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, seguro.getIdTrabajador());
                stmt.setDate(2, Date.valueOf(seguro.getFechaInicio()));
                stmt.setDate(3, seguro.getFechaFin() != null ? Date.valueOf(seguro.getFechaFin()) : null);
                stmt.setString(4, seguro.getEstado());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int idSeguro = generatedKeys.getInt(1);

                            // Insertar beneficiarios
                            for (Beneficiario beneficiario : seguro.getBeneficiarios()) {
                                beneficiario.setIdSeguroVidaLey(idSeguro);
                                beneficiarioDAO.insertar(beneficiario, conn);
                            }

                            conn.commit();
                            return idSeguro;
                        }
                    }
                }
                conn.rollback();
            }
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            Logger.error("Error al insertar Seguro Vida Ley: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                Logger.error("Error al insertar Seguro Vida Ley: " + e.getMessage());
            }
        }
        return -1;
    }

    /**
     * Busca Seguro Vida Ley por ID con sus beneficiarios.
     */
    public SeguroVidaLey buscarPorId(int id) {
        String sql = "SELECT * FROM SeguroVidaLey WHERE id_seguro_vida_ley = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    SeguroVidaLey seguro = mapearResultSet(rs);
                    seguro.setBeneficiarios(beneficiarioDAO.obtenerPorSeguro(id));
                    return seguro;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar Seguro Vida Ley por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene Seguros Vida Ley por trabajador.
     */
    public List<SeguroVidaLey> obtenerPorTrabajador(int idTrabajador) {
        List<SeguroVidaLey> seguros = new ArrayList<>();
        String sql = "SELECT * FROM SeguroVidaLey WHERE id_trabajador = ? ORDER BY fecha_inicio DESC";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTrabajador);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SeguroVidaLey seguro = mapearResultSet(rs);
                    seguro.setBeneficiarios(beneficiarioDAO.obtenerPorSeguro(seguro.getIdSeguroVidaLey()));
                    seguros.add(seguro);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener Seguros Vida Ley por trabajador: " + e.getMessage());
        }
        return seguros;
    }

    
    public boolean yaExistePorTrabajadorVidaLey(int id_Trabajador) throws SQLException{
        String sql = "SELECT COUNT(*) FROM segurovidaley WHERE id_trabajador = ? AND estado = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id_Trabajador);
            stmt.setString(2, "Activo");
            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    int count = rs.getInt(1);
                    
                if(count>0){
                    Logger.error("Seguro ya existente");
                    Logger.titulo("ID de trabajador existente: " + id_Trabajador);
                    Logger.separador();
                    return false;
                    
                }else{
                    Logger.ok("Seguro no existente, generando un nuevo seguro...");

                    return true;
                }
                }
                
            }
        }catch(SQLException e){
            Logger.error("Error al validar seguro existente del trabajador | id_trabajador = " + id_Trabajador);
            Logger.error("Error " + e.getMessage());
            Logger.separador();
        }
        return false;
    }
    /**
     * Actualiza un Seguro Vida Ley y sus beneficiarios.
     */
    public boolean actualizar(SeguroVidaLey seguro) {
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);

            // Actualizar seguro
            String sql = "UPDATE SeguroVidaLey SET id_trabajador = ?, fecha_inicio = ?, "
                    + "fecha_fin = ?, estado = ? WHERE id_seguro_vida_ley = ?";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, seguro.getIdTrabajador());
                stmt.setDate(2, Date.valueOf(seguro.getFechaInicio()));
                stmt.setDate(3, seguro.getFechaFin() != null ? Date.valueOf(seguro.getFechaFin()) : null);
                stmt.setString(4, seguro.getEstado());
                stmt.setInt(5, seguro.getIdSeguroVidaLey());

                if (stmt.executeUpdate() > 0) {
                    // Eliminar beneficiarios existentes y agregar nuevos
                    beneficiarioDAO.eliminarPorSeguro(seguro.getIdSeguroVidaLey(), conn);

                    for (Beneficiario beneficiario : seguro.getBeneficiarios()) {
                        beneficiario.setIdSeguroVidaLey(seguro.getIdSeguroVidaLey());
                        beneficiarioDAO.insertar(beneficiario, conn);
                    }

                    conn.commit();
                    return true;
                }
                conn.rollback();
            }
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            System.err.println("Error al actualizar Seguro Vida Ley: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
            }
        }
        return false;
    }

    /**
     * Elimina un Seguro Vida Ley y sus beneficiarios.
     */
    public boolean eliminar(int id) {
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);

            // Primero eliminar beneficiarios
            beneficiarioDAO.eliminarPorSeguro(id, conn);

            // Luego eliminar seguro
            String sql = "DELETE FROM SeguroVidaLey WHERE id_seguro_vida_ley = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                boolean result = stmt.executeUpdate() > 0;
                conn.commit();
                return result;
            }
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            System.err.println("Error al eliminar Seguro Vida Ley: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
            }
        }
        return false;
    }

    /**
     * Mapea ResultSet a objeto SeguroVidaLey.
     */
    private SeguroVidaLey mapearResultSet(ResultSet rs) throws SQLException {
        SeguroVidaLey seguro = new SeguroVidaLey();
        seguro.setIdSeguroVidaLey(rs.getInt("id_seguro_vida_ley"));
        seguro.setIdTrabajador(rs.getInt("id_trabajador"));
        seguro.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());

        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null) {
            seguro.setFechaFin(fechaFin.toLocalDate());
        }

        seguro.setEstado(rs.getString("estado"));
        return seguro;
    }

    /**
     * Obtiene todos los Seguros de Vida Ley.
     */
    public List<SeguroVidaLey> listarTodos() {
        List<SeguroVidaLey> seguros = new ArrayList<>();
        String sql = "SELECT sv.id_seguro_vida_ley, sv.id_trabajador,sv.fecha_inicio, sv.fecha_fin, sv.estado, b.nombres ,b.apellidos,b.parentesco, b.porcentaje FROM  segurovidaley sv  INNER JOIN beneficiario b ON sv.id_seguro_vida_ley = b.id_seguro_vida_ley ORDER BY sv.id_seguro_vida_ley DESC";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SeguroVidaLey seguro = mapearResultSet(rs);
                seguros.add(seguro);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar todos los Seguros Vida Ley: " + e.getMessage());
        }
        return seguros;
    }

    public List<SeguroVidaLeyGeneralDTO> listarGeneral() throws SQLException {
        List<SeguroVidaLeyGeneralDTO> lista = new ArrayList<>();
        
             String sql = "SELECT sv.id_seguro_vida_ley, sv.id_trabajador,sv.fecha_inicio, sv.fecha_fin, sv.estado, b.nombres ,b.apellidos,b.parentesco, b.porcentaje FROM  segurovidaley sv  INNER JOIN beneficiario b ON sv.id_seguro_vida_ley = b.id_seguro_vida_ley";
             
             try (Connection conn = dbConnection.getConnection()){
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 try(ResultSet rs = stmt.executeQuery(sql)){
                     if(rs.next()){
                         SeguroVidaLeyGeneralDTO dto = new SeguroVidaLeyGeneralDTO();
                         
                         dto.setId(rs.getInt("sv.id_seguro_vida_ley"));
                         dto.setId_trabajador(rs.getInt("sv.id_trabajador"));
                         dto.setFecha_inicio(rs.getDate("sv.fecha_inicio"));
                         dto.setFecha_fin(rs.getDate("sv.fecha_fin"));
                         dto.setEstado(rs.getString("sv.estado"));
                         
                         dto.setNombres(rs.getString("b.nombres"));
                         dto.setApellidos(rs.getString("b.apellidos"));
                         dto.setParentesco(rs.getString("b.parentesco"));
                         dto.setPorcentaje(rs.getInt("b.porcentaje"));
                         
                         lista.add(dto);
                     }
                     
                     
                 }}catch(SQLException e){
                     System.out.println("Error al llamar los datos generales" + e.getMessage());
                 }
             
             return lista;
    }
    
    

    /**
     * Obtiene Seguros de Vida Ley activos.
     */
    public List<SeguroVidaLey> obtenerActivos() {
        List<SeguroVidaLey> seguros = new ArrayList<>();
        String sql = "SELECT sv.id_seguro_vida_ley, sv.id_trabajador,sv.fecha_inicio, sv.fecha_fin, sv.estado, b.nombres ,b.apellidos,b.parentesco, b.porcentaje FROM \n"
                + " segurovidaley sv \n"
                + " INNER JOIN beneficiario b\n"
                + " ON sv.id_seguro_vida_ley = b.id_seguro_vida_ley WHERE sv.estado = 'Activo' ORDER BY sv.fecha_inicio DESC";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SeguroVidaLey seguro = mapearResultSet(rs);
                seguros.add(seguro);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener Seguros Vida Ley activos: " + e.getMessage());
        }
        return seguros;
    }

    
    public boolean seguroActivo(int idSeguroVidaLey) throws SQLException{
        String sql = "SELECT estado FROM segurovidaley WHERE id_seguro_vida_ley = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idSeguroVidaLey);
            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    String estado = rs.getString("estado");
                    return estado == "Activo";
                }
            }
        }catch(SQLException e){
            System.out.println("Error al verificar estaod de seguro vida Ley: " + e.getMessage());
            
            
        }
        return false;
    }
    
    
    public boolean estadoVencido(int idSeguroVidaLey) throws SQLException{
        String sql = "UPDATE segurovidaley SET estado = ? WHERE id_Seguro_Vida_Ley = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "Vencido");
            stmt.setInt(2, idSeguroVidaLey);
            
           int count = stmt.executeUpdate();
           
           return count >0;
               
            }catch(SQLException e){
                System.out.println("Error al poner el estado del seguro Vida Ley en inactivo: " + e.getMessage());
        }
        return false;
    }
    
    
    
   
    public boolean actualizarEstado(int id_seguro_vidaley, String estado) throws SQLException{
        
        Logger.titulo("Entrando al Dao de actualizar estado de Seguro Vida Ley");
        String sql = "UPDATE segurovidaley SET estado = ? WHERE id_seguro_vida_ley = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, estado);
            stmt.setInt(2, id_seguro_vidaley);
            
            return stmt.executeUpdate()>0;
            
        }catch(SQLException e){
             Logger.error("Error al actualizar el estado del seguro del trabajador");
           Logger.titulo("Datos de la actualización fallida");
           Logger.info("Id de seguro scrt: " + id_seguro_vidaley);
           Logger.info("Error al cambiar el estado a: " + estado);
           Logger.error("Error: " +e.getMessage());
            
        }
        return false;
    }
    
    
    
}




