package com.winsan.dao;

import com.winsan.model.Asistencia;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO (Data Access Object) para la entidad Asistencia.
 * Maneja todas las operaciones CRUD relacionadas con la asistencia de trabajadores.
 */
public class AsistenciaDAO {
    private DatabaseConnection dbConnection;

    public AsistenciaDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo registro de asistencia en la base de datos.
     * @param asistencia Objeto Asistencia a insertar
     * @return ID de la asistencia insertada, -1 si hay error
     */
    public int insertar(Asistencia asistencia) {
        String sql = "INSERT INTO Asistencia (id_trabajador, fecha, hora_ingreso, hora_salida, lugar_trabajo, " +
                     "detalle_labor, horas_trabajadas, horas_extras_25, horas_extras_35, es_feriado_domingo, doble_Turno) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, asistencia.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(asistencia.getFecha()));
            stmt.setTime(3, Time.valueOf(asistencia.getHoraIngreso()));
            stmt.setTime(4, asistencia.getHoraSalida() != null ? Time.valueOf(asistencia.getHoraSalida()) : null);
            stmt.setString(5, asistencia.getLugarTrabajo());
            stmt.setString(6, asistencia.getDetalleLabor());
            stmt.setBigDecimal(7, asistencia.getHorasTrabajadas());
            stmt.setBigDecimal(8, asistencia.getHorasExtras25());
            stmt.setBigDecimal(9, asistencia.getHorasExtras35());
            stmt.setBoolean(10, asistencia.isEsFeriadoDomingo());
            stmt.setBigDecimal(11, asistencia.getDobleTurno());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        asistencia.setIdAsistencia(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar asistencia: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Busca una asistencia por su ID.
     * @param id ID de la asistencia
     * @return Objeto Asistencia o null si no se encuentra
     */
    public Asistencia buscarPorId(int id) {
        String sql = "SELECT * FROM Asistencia WHERE id_asistencia = ? ORDER BY id_asistencia DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar asistencia por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca asistencia por trabajador y fecha.
     * @param idTrabajador ID del trabajador
     * @param fecha Fecha de la asistencia
     * @return Objeto Asistencia o null si no se encuentra
     */
    public Asistencia buscarPorTrabajadorYFecha(int idTrabajador, LocalDate fecha) {
        String sql = "SELECT * FROM Asistencia WHERE id_trabajador = ? AND fecha = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setDate(2, Date.valueOf(fecha));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar asistencia por trabajador y fecha: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todas las asistencias de un trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de asistencias del trabajador
     */
    public List<Asistencia> obtenerPorTrabajador(int idTrabajador) {
        List<Asistencia> asistencias = new ArrayList<>();
        String sql = "SELECT * FROM Asistencia WHERE id_trabajador = ? ORDER BY fecha DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asistencias por trabajador: " + e.getMessage());
        }
        return asistencias;
    }

    /**
     * Obtiene asistencias por rango de fechas.
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de asistencias en el rango de fechas
     */
    public List<Asistencia> obtenerPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Asistencia> asistencias = new ArrayList<>();
        String sql = "SELECT * FROM Asistencia WHERE fecha BETWEEN ? AND ? ORDER BY fecha DESC, id_trabajador";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fechaInicio));
            stmt.setDate(2, Date.valueOf(fechaFin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asistencias por rango de fechas: " + e.getMessage());
        }
        return asistencias;
    }
    
    

    
    public List<Asistencia> obtenerNoPagadas(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
    List<Asistencia> asistencias = new ArrayList<>();
    String sql = "SELECT * FROM Asistencia WHERE id_trabajador = ? AND fecha BETWEEN ? AND ? AND pagado = 'PENDIENTE' ORDER BY fecha ASC";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idTrabajador);
        stmt.setDate(2, Date.valueOf(fechaInicio));
        stmt.setDate(3, Date.valueOf(fechaFin));

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                asistencias.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener asistencias no pagadas: " + e.getMessage());
    }

    return asistencias;
}

    
    
    public void marcarComoPagado(List<Asistencia> asistencias, int idPago) {
    if (asistencias == null || asistencias.isEmpty()) {
        return; // No hay asistencias que marcar
    }

    String sql = "UPDATE Asistencia SET pagado = 'PAGADO', id_pago_horas = ? WHERE id_asistencia = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        for (Asistencia a : asistencias) {
            stmt.setInt(1, idPago);
            stmt.setInt(2, a.getIdAsistencia());
            stmt.addBatch();
        }

        stmt.executeBatch(); // Ejecuta todas las actualizaciones de una vez

    } catch (SQLException e) {
        System.err.println("Error al marcar asistencias como pagadas: " + e.getMessage());
    }
}

    
    
    /**
     * Obtiene asistencias de un trabajador en un rango de fechas.
     * @param idTrabajador ID del trabajador
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de asistencias del trabajador en el rango de fechas
     */
    public List<Asistencia> obtenerPorTrabajadorYRangoFechas(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Asistencia> asistencias = new ArrayList<>();
        String sql = "SELECT * FROM Asistencia WHERE id_trabajador = ? AND fecha BETWEEN ? AND ? ORDER BY fecha DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idTrabajador);
            stmt.setDate(2, Date.valueOf(fechaInicio));
            stmt.setDate(3, Date.valueOf(fechaFin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asistencias por trabajador y rango de fechas: " + e.getMessage());
        }
        return asistencias;
    }

    /**
     * Obtiene asistencias sin salida registrada.
     * @return Lista de asistencias sin salida
     */
    public List<Asistencia> obtenerSinSalida() {
        List<Asistencia> asistencias = new ArrayList<>();
        String sql = "SELECT * FROM Asistencia WHERE hora_salida IS NULL ORDER BY fecha DESC, id_trabajador";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                asistencias.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener asistencias sin salida: " + e.getMessage());
        }
        return asistencias;
    }

    /**
     * Actualiza una asistencia existente.
     * @param asistencia Objeto Asistencia con los datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizar(Asistencia asistencia) {
        String sql = "UPDATE Asistencia SET id_trabajador = ?, fecha = ?, hora_ingreso = ?, hora_salida = ?, " +
                     "lugar_trabajo = ?, detalle_labor = ?, horas_trabajadas = ?, horas_extras_25 = ?, " +
                     "horas_extras_35 = ?, es_feriado_domingo = ?, doble_Turno = ? WHERE id_asistencia = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, asistencia.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(asistencia.getFecha()));
            stmt.setTime(3, Time.valueOf(asistencia.getHoraIngreso()));
            stmt.setTime(4, asistencia.getHoraSalida() != null ? Time.valueOf(asistencia.getHoraSalida()) : null);
            stmt.setString(5, asistencia.getLugarTrabajo());
            stmt.setString(6, asistencia.getDetalleLabor());
            stmt.setBigDecimal(7, asistencia.getHorasTrabajadas());
            stmt.setBigDecimal(8, asistencia.getHorasExtras25());
            stmt.setBigDecimal(9, asistencia.getHorasExtras35());
            stmt.setBoolean(10, asistencia.isEsFeriadoDomingo());
            stmt.setBigDecimal(11, asistencia.getDobleTurno());
            stmt.setInt(12, asistencia.getIdAsistencia());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar asistencia: " + e.getMessage());
            return false;
        }
    }
    
    
    public boolean actualizarDetalleLabor(Asistencia asistencia,String detalle) throws SQLException{
        String sql = "UPDATE asistencia SET detalle_labor = ? WHERE id_asistencia = ?";
        
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, detalle);
            stmt.setInt(2, asistencia.getIdAsistencia());
            
            return stmt.executeUpdate() > 0;
        }catch(SQLException ex){
         
            Logger.error("[DAO] Error al actualizar el detalle labor en la base de datos: " + ex.getMessage());
            throw ex;
        }

    }

    /**
     * Elimina una asistencia por su ID.
     * @param id ID de la asistencia a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Asistencia WHERE id_asistencia = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar asistencia: " + e.getMessage());
            return false;
        }
    }

    
    public List<Asistencia> buscarAsistencia(Integer idTrabajador,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String lugarTrabajo,String estado, int limit,int offset) throws SQLException{
        List <Asistencia> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM asistencia WHERE fecha BETWEEN ? AND ?");
        
        List<Object> parametros = new ArrayList<>();
        
        parametros.add(Date.valueOf(fechaInicio));
        parametros.add(Date.valueOf(fechaFin));
        
     
        
            if(idTrabajador != null && idTrabajador != 0){
                sql.append(" AND id_trabajador = ?");
                parametros.add(idTrabajador);
            }
            
            if(lugarTrabajo !=null && !lugarTrabajo.equalsIgnoreCase("TODOS")){
                sql.append(" AND lugar_trabajo = ?");
                parametros.add(lugarTrabajo);
                
            }
            
            if((estado != null && !estado.isBlank()) || !estado.equalsIgnoreCase("TODOS")){
                if(estado.equalsIgnoreCase("PENDIENTE")){
                    sql.append(" AND hora_salida IS NULL");
                    
                }else if(estado.equalsIgnoreCase("COMPLETO")){
                    sql.append(" AND hora_salida IS NOT NULL");
                   
                }
            }
            
            
            sql.append(" ORDER BY fecha DESC");
            sql.append("  LIMIT ?, ?");
            
            parametros.add(offset);
            parametros.add(limit);
            try(Connection conn = dbConnection.getConnection()){
                
                
                PreparedStatement stmt = conn.prepareStatement(sql.toString());
                
                for(int i = 0; i <parametros.size(); i++){
                    stmt.setObject(i+1, parametros.get(i));
                }
                
                try(ResultSet rs = stmt.executeQuery()){
                    while(rs.next()){
                    lista.add(mapearResultSet(rs));
                    }
                }
        }catch(SQLException e){
            Logger.error("[DAO] Error al buscar asistencia flexible en la base de datos: " + e.getMessage());
        }
            return lista;
    }
    
    
    
    /**
     * Mapea un ResultSet a un objeto Asistencia.
     * @param rs ResultSet de la consulta
     * @return Objeto Asistencia
     * @throws SQLException Si hay error al acceder a los datos
     */
    private Asistencia mapearResultSet(ResultSet rs) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsistencia(rs.getInt("id_asistencia"));
        asistencia.setIdTrabajador(rs.getInt("id_trabajador"));
        asistencia.setFecha(rs.getDate("fecha").toLocalDate());
        asistencia.setHoraIngreso(rs.getTime("hora_ingreso").toLocalTime());
        
        Time horaSalida = rs.getTime("hora_salida");
        if (horaSalida != null) {
            asistencia.setHoraSalida(horaSalida.toLocalTime());
        }
        
        asistencia.setLugarTrabajo(rs.getString("lugar_trabajo"));
        asistencia.setDetalleLabor(rs.getString("detalle_labor"));
        asistencia.setHorasTrabajadas(rs.getBigDecimal("horas_trabajadas"));
        asistencia.setHorasExtras25(rs.getBigDecimal("horas_extras_25"));
        asistencia.setHorasExtras35(rs.getBigDecimal("horas_extras_35"));
        asistencia.setEsFeriadoDomingo(rs.getBoolean("es_feriado_domingo"));
        asistencia.setDobleTurno(rs.getBigDecimal("doble_Turno"));
        
        return asistencia;
    }
    
    
    public int contar() throws SQLException{
        String sql  = "SELECT COUNT(*) FROM asistencia";
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            ResultSet rs = stmt.executeQuery();
            
            if(rs.next()){
                int rsr = rs.getInt(1);
                 return rsr;
            }
           
           
        }catch(SQLException ex){
            Logger.error("[DAO] Error al contar el numero de asistencias en la base de datos: " + ex.getMessage());
        }
        return 0;
    }
    
    public boolean actualizacionFlexible(Asistencia asistencia) throws SQLException{
        
        StringBuilder sql = new StringBuilder("UPDATE asistencia SET lugar_trabajo = ?,detalle_labor = ?");
        List <Object> parametros = new ArrayList<>();
        
        parametros.add(asistencia.getLugarTrabajo());
        parametros.add(asistencia.getDetalleLabor());
        
        if(asistencia.getHoraIngreso() != null ){
            parametros.add(asistencia.getHoraIngreso());
            sql.append(",hora_ingreso = ?");
        }
        
         if(asistencia.getHoraSalida()!= null ){
            parametros.add(asistencia.getHoraSalida());
            sql.append(",hora_salida = ?");
        }
         
         sql.append(" WHERE id_asistencia = ?");
         
         parametros.add(asistencia.getIdAsistencia());
         
        try(Connection conn = dbConnection.getConnection()){
           PreparedStatement stmt = conn.prepareStatement(sql.toString());
           
           for(int i = 0; i < parametros.size(); i++){
               stmt.setObject(i+1, parametros.get(i));
           }
           
           return stmt.executeUpdate() > 0;
        }catch(SQLException ex){
            Logger.error("[DAO] Erro al actualizar de manera felxible la asistencia del trabajador: "  + ex.getMessage());
        }
        return false;
        }
        
    }


