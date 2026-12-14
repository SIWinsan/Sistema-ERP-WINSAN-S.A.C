package com.winsan.dao;

import com.winsan.model.Pago;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.LogHelper;
import java.math.BigDecimal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad Pago. Maneja todas las
 * operaciones CRUD relacionadas con los pagos.
 */
public class PagoDAO {

    private DatabaseConnection dbConnection;

    public PagoDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo pago en la base de datos.
     *
     * @param pago Objeto Pago a insertar
     * @return ID del pago insertado, -1 si hay error
     */
    public int insertar(Pago pago) {
        String sql = "INSERT INTO Pago (id_trabajador, periodo, fecha_pago, sueldo_neto, adelantos, "
                + "prestamos, descuentos, bonos, cts, gratificaciones, vacaciones, liquidacion, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, pago.getIdTrabajador());
            stmt.setString(2, pago.getPeriodo());
            stmt.setDate(3, Date.valueOf(pago.getFechaPago()));
            stmt.setBigDecimal(4, pago.getSueldoNeto());
            stmt.setBigDecimal(5, pago.getAdelantos());
            stmt.setBigDecimal(6, pago.getPrestamos());
            stmt.setBigDecimal(7, pago.getDescuentos());
            stmt.setBigDecimal(8, pago.getBonos());
            stmt.setBigDecimal(9, pago.getCts());
            stmt.setBigDecimal(10, pago.getGratificaciones());
            stmt.setBigDecimal(11, pago.getVacaciones());
            stmt.setBigDecimal(12, pago.getLiquidacion());
            stmt.setString(13, pago.getObservaciones());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        pago.setIdPago(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar pago: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca un pago por su ID.
     *
     * @param id ID del pago
     * @return Objeto Pago o null si no se encuentra
     */
    public Pago buscarPorId(int id) {
        String sql = "SELECT * FROM Pago WHERE id_pago = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar pago por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene pagos de un trabajador por un período específico.
     *
     * @param idTrabajador ID del trabajador
     * @param periodo Período del pago (por ejemplo "9/2025")
     * @return Lista de pagos del trabajador en ese período
     */
    public List<Pago> obtenerPorTrabajadorYPeriodo(int idTrabajador, String periodo) {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM Pago WHERE id_trabajador = ? AND periodo = ? ORDER BY fecha_pago DESC";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTrabajador);
            stmt.setString(2, periodo);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pagos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pagos por trabajador y período: " + e.getMessage());
        }
        return pagos;
    }

    /**
     * Obtiene todos los pagos de un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @return Lista de pagos del trabajador
     */
    public List<Pago> obtenerPorTrabajador(int idTrabajador) {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM Pago WHERE id_trabajador = ? ORDER BY fecha_pago DESC";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTrabajador);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pagos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pagos por trabajador: " + e.getMessage());
        }
        return pagos;
    }

    /**
     * Obtiene pagos por período.
     *
     * @param periodo Período del pago
     * @return Lista de pagos del período
     */
    public List<Pago> obtenerPorPeriodo(String periodo) {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM Pago WHERE periodo = ? ORDER BY id_trabajador";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, periodo);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pagos.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pagos por período: " + e.getMessage());
        }
        return pagos;
    }

    /**
     * Obtiene todos los pagos.
     *
     * @return Lista de todos los pagos
     */
    public List<Pago> obtenerTodos() {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM Pago ORDER BY fecha_pago DESC, id_trabajador";

        try (Connection conn = dbConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pagos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los pagos: " + e.getMessage());
        }
        return pagos;
    }

    /**
     * Actualiza un pago existente.
     *
     * @param pago Objeto Pago con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizar(Pago pago) {
        String sql = "UPDATE Pago SET id_trabajador = ?, periodo = ?, fecha_pago = ?, sueldo_neto = ?, "
                + "adelantos = ?, prestamos = ?, descuentos = ?, bonos = ?, cts = ?, gratificaciones = ?, "
                + "vacaciones = ?, liquidacion = ?, observaciones = ? WHERE id_pago = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pago.getIdTrabajador());
            stmt.setString(2, pago.getPeriodo());
            stmt.setDate(3, Date.valueOf(pago.getFechaPago()));
            stmt.setBigDecimal(4, pago.getSueldoNeto());
            stmt.setBigDecimal(5, pago.getAdelantos());
            stmt.setBigDecimal(6, pago.getPrestamos());
            stmt.setBigDecimal(7, pago.getDescuentos());
            stmt.setBigDecimal(8, pago.getBonos());
            stmt.setBigDecimal(9, pago.getCts());
            stmt.setBigDecimal(10, pago.getGratificaciones());
            stmt.setBigDecimal(11, pago.getVacaciones());
            stmt.setBigDecimal(12, pago.getLiquidacion());
            stmt.setString(13, pago.getObservaciones());
            stmt.setInt(14, pago.getIdPago());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar pago: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un pago por su ID.
     *
     * @param id ID del pago a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Pago WHERE id_pago = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar pago: " + e.getMessage());
            return false;
        }
    }

    public boolean verificarPagoCtf(int idTrabajador, String periodo) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM pago WHERE cts > 0 AND id_trabajador = ? AND periodo = ?";

        try (Connection conn = dbConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idTrabajador);
            stmt.setString(2, periodo);
            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                 int total = rs.getInt("total");
                 System.out.println("//////////////" + total);
                        return total > 0;
                   
                    }
                }

            } catch (SQLException e) {
                System.out.println("Error al buscar CTS por periodo" + e.getMessage());
              
            }
            return false;
    }
    
    public boolean verificarGratificacion(int idTrabajador,String perdiodo) throws SQLException {
        String sql = "SELECT 1 FROM pago WHERE gratificaciones > 0 AND id_trabajador = ? AND periodo = ? ";
        
        try(Connection conn = dbConnection.getConnection()){
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, idTrabajador);
            stmt.setString(2, perdiodo);
            
            try(ResultSet rs = stmt.executeQuery()){
              return rs.next();
                }
            }catch(SQLException e){
                System.out.println("Error al encontrar el pago de gratificacion " + e.getMessage());
                return false;
                        
            
        }
    }
    
  
    public boolean verificarVacacionesPorTrabajador (int idTrabajador, String periodo) throws SQLException{
       String sql =" SELECT COUNT(*) FROM  pago WHERE id_trabajador = ? AND periodo = ? AND observaciones LIKE '%vacaciones%'";
       
       try(Connection conn = dbConnection.getConnection()){
           PreparedStatement stmt = conn.prepareStatement(sql);
           
           stmt.setInt(1, idTrabajador);
           stmt.setString(2, periodo);
          
           try(ResultSet rs = stmt.executeQuery()){
              if(rs.next()){
                 int count = rs.getInt(1);
                 return count==0;
              }                     
           }catch(SQLException e){
               System.out.println("Error al verificar pagos por vaciones o Vacacions pagadas");
           }
           
       }
           return true;
       }
     

    
    public boolean validarGratificacion (int idTrabajador, String periodo) throws SQLException{
        String sql = "SELECT COUNT(*) FROM pago where id_trabajador = ? AND periodo = ? AND gratificaciones > 0";
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idTrabajador);
            stmt.setString(2, periodo);
            
            try(ResultSet rs = stmt.executeQuery()){
                int count = rs.getInt(1);
                return count > 0;
            }
        }catch(SQLException e){
            System.out.println("Error al validar pago de gratificaciones");
             e.printStackTrace();  
             throw e;
        }
        
    }
   
   
   public BigDecimal pagoTrabajador (int idTrabajador) throws SQLException{
       
       String sql = "SELECT sueldo_base FROM trabajador where id_trabajador = ?";
       try(Connection conn = dbConnection.getConnection()){
           
           PreparedStatement stmt = conn.prepareStatement(sql);
           
           stmt.setInt(1, idTrabajador);
           
        try(ResultSet rs = stmt.executeQuery()){
            if(rs.next()){
                return rs.getBigDecimal("sueldo_base");
            }
            System.out.println("Error al traer el pago por trabajador");
           }
           
         
       }catch(SQLException e ){
           System.out.println("Error al buscar el sueldo base por trabajador " + e.getMessage());
           return BigDecimal.ZERO;
       }
       return BigDecimal.ZERO;
   }
    /**
     * Mapea un ResultSet a un objeto Pago.
     *
     * @param rs ResultSet de la consulta
     * @return Objeto Pago
     * @throws SQLException Si hay error al acceder a los datos
     */
    private Pago mapearResultSet(ResultSet rs) throws SQLException {
        Pago pago = new Pago();
        pago.setIdPago(rs.getInt("id_pago"));
        pago.setIdTrabajador(rs.getInt("id_trabajador"));
        pago.setPeriodo(rs.getString("periodo"));
        pago.setFechaPago(rs.getDate("fecha_pago").toLocalDate());
        pago.setSueldoNeto(rs.getBigDecimal("sueldo_neto"));
        pago.setAdelantos(rs.getBigDecimal("adelantos"));
        pago.setPrestamos(rs.getBigDecimal("prestamos"));
        pago.setDescuentos(rs.getBigDecimal("descuentos"));
        pago.setBonos(rs.getBigDecimal("bonos"));
        pago.setCts(rs.getBigDecimal("cts"));
        pago.setGratificaciones(rs.getBigDecimal("gratificaciones"));
        pago.setVacaciones(rs.getBigDecimal("vacaciones"));
        pago.setLiquidacion(rs.getBigDecimal("liquidacion"));
        pago.setObservaciones(rs.getString("observaciones"));
        return pago;
    }
}
