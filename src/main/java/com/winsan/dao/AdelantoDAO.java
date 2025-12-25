package com.winsan.dao;

import com.winsan.model.Adelanto;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.LogHelper;
import java.math.BigDecimal;

import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;


/**
 * Clase DAO (Data Access Object) para la entidad Adelanto.
 * Maneja todas las operaciones CRUD relacionadas con los adelantos.
 */
public class AdelantoDAO {
    private DatabaseConnection dbConnection;

    
    
    
    public AdelantoDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo adelanto en la base de datos.
     * @param adelanto Objeto Adelanto a insertar
     * @return ID del adelanto insertado, -1 si hay error
     */
    public int insertar(Adelanto adelanto) {
        String sql = "INSERT INTO Adelanto (id_trabajador, fecha_adelanto, monto, periodo_descuento,estado,deuda) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, adelanto.getIdTrabajador());
            stmt.setDate(2, Date.valueOf(adelanto.getFechaAdelanto()));
            stmt.setBigDecimal(3, adelanto.getMonto());
            LocalDate fecha = adelanto.getFechaAdelanto();
           
            stmt.setString(4, adelanto.getPeriodoDescuento());
            stmt.setString(5, adelanto.getEstado() != null ? adelanto.getEstado() : "PENDIENTE");
            stmt.setString(6, adelanto.getDeuda()!= null ? adelanto.getDeuda(): "PENDIENTE");
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        adelanto.setIdAdelanto(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar adelanto: " + e.getMessage());
        }
        return -1;
    }

    
    public boolean marcarComoCancelado(int idAdelanto) {
    String sql = "UPDATE Adelanto SET estado = 'CANCELADO' WHERE id_adelanto = ?";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idAdelanto);
        return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error al marcar adelanto como cancelado: " + e.getMessage());
        return false;
    }
}
    
   

    /**
     * Busca un adelanto por su ID.
     * @param id ID del adelanto
     * @return Objeto Adelanto o null si no se encuentra
     */
    public Adelanto buscarPorId(int id) {
        String sql = "SELECT * FROM Adelanto WHERE id_adelanto = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar adelanto por ID: " + e.getMessage());
        }
        return null;
    }


    
  public List<Adelanto> obtenerDeudasPorPeriodoDescuento(int idTrabajador, String periodoDescuento) {
    List<Adelanto> adelantos = new ArrayList<>();
    String sql = "SELECT * FROM Adelanto WHERE id_trabajador = ? AND periodo_descuento = ? AND deuda = 'PENDIENTE'";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idTrabajador);
        stmt.setString(2, periodoDescuento);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener adelantos por periodo_descuento: " + e.getMessage());
    }
    return adelantos;
}


    
    
public boolean actualizarDeuda(int idAdelanto, String nuevaDeuda) throws SQLException {
    LogHelper.log("🗄️ AdelantoDAO → Entró al método actualizarAdelanto()");
System.out.println("🗄️ AdelantoDAO → Entró al método actualizarAdelanto()");

    
    LogHelper.log("Ejecutando actualizarDeuda para ID=" + idAdelanto + " con valor='" + nuevaDeuda + "'");
    String sql = "UPDATE Adelanto SET deuda = ? WHERE id_adelanto = ?";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, nuevaDeuda);
        stmt.setInt(2, idAdelanto);
        int rows = stmt.executeUpdate();
        LogHelper.log("🗄️ AdelantoDAO → UPDATE ejecutado. Filas afectadas: " + rows);

        LogHelper.log("Filas afectadas en actualizarDeuda: " + rows);
        return rows > 0;
    }
}



    
    /**
 * Obtiene adelantos pendientes de un trabajador en un período específico.
 */
public List<Adelanto> obtenerPendientesPorTrabajadorYPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
    List<Adelanto> adelantos = new ArrayList<>();
    String sql = "SELECT * FROM Adelanto WHERE id_trabajador = ? AND fecha_adelanto BETWEEN ? AND ? " +
                 "AND estado = 'PENDIENTE' ORDER BY fecha_adelanto DESC";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idTrabajador);
        stmt.setDate(2, Date.valueOf(fechaInicio));
        stmt.setDate(3, Date.valueOf(fechaFin));

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener adelantos pendientes por trabajador y período: " + e.getMessage());
    }
    return adelantos;
}










public List<Adelanto> obtenerPorTrabajadorYPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
    List<Adelanto> adelantos = new ArrayList<>();
    String sql = "SELECT * FROM Adelanto WHERE id_trabajador = ? AND fecha_adelanto BETWEEN ? AND ? ORDER BY fecha_adelanto DESC";
    
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idTrabajador);
        stmt.setDate(2, Date.valueOf(fechaInicio));
        stmt.setDate(3, Date.valueOf(fechaFin));

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener adelantos por trabajador y período: " + e.getMessage());
    }
    return adelantos;
}


/**
 * Obtiene el total de adelantos otorgados a un trabajador en un período específico.
 */
/**
 * Obtiene el total de adelantos otorgados (y aún pendientes) a un trabajador en un período específico.
 */
public BigDecimal obtenerTotalOtorgadoPorTrabajadorYPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
    String sql = "SELECT COALESCE(SUM(monto),0) FROM Adelanto " +
                 "WHERE id_trabajador = ? AND fecha_adelanto BETWEEN ? AND ?";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idTrabajador);
        stmt.setDate(2, Date.valueOf(fechaInicio));
        stmt.setDate(3, Date.valueOf(fechaFin));
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
    }
    return BigDecimal.ZERO;
}






 /**
 * Obtiene adelantos pendientes de descuento de un trabajador.
 * @param idTrabajador ID del trabajador
 * @return Lista de adelantos pendientes
 */
    
public List<Adelanto> obtenerPendientesPorTrabajador(int idTrabajador) {
    List<Adelanto> adelantos = new ArrayList<>();
    String sql = "SELECT * FROM Adelanto WHERE id_trabajador = ? AND estado = 'PENDIENTE' ORDER BY fecha_adelanto DESC";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idTrabajador);

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener adelantos pendientes por trabajador: " + e.getMessage());
    }
    return adelantos;
}
    

    /**
     * Obtiene todos los adelantos.
     * @return Lista de todos los adelantos
     */
    public List<Adelanto> obtenerTodos() {
        List<Adelanto> adelantos = new ArrayList<>();
        String sql = "SELECT * FROM Adelanto ORDER BY fecha_adelanto DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los adelantos: " + e.getMessage());
        }
        return adelantos;
    }

    /**
 * Actualiza un adelanto existente.
 * @param adelanto Objeto Adelanto con los datos actualizados
 * @return true si la actualización fue exitosa
 */
public boolean actualizar(Adelanto adelanto) {
    String sql = "UPDATE Adelanto SET id_trabajador = ?, fecha_adelanto = ?, monto = ?, " +
                 "periodo_descuento = ?, estado = ? WHERE id_adelanto = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, adelanto.getIdTrabajador());
        stmt.setDate(2, Date.valueOf(adelanto.getFechaAdelanto()));
        stmt.setBigDecimal(3, adelanto.getMonto());
        stmt.setString(4, adelanto.getPeriodoDescuento());
        stmt.setString(5, adelanto.getEstado());
        stmt.setInt(6, adelanto.getIdAdelanto());
        
        return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error al actualizar adelanto: " + e.getMessage());
        return false;
    }
}


/**
 * Obtiene la suma de montos de adelantos cuyo periodo_descuento coincide con el periodo dado
 * y cuyo campo deuda = 'PENDIENTE'.
 * periodo debe estar en formato "YYYY-MM"
 */
public BigDecimal obtenerTotalDeudaPorPeriodo(int idTrabajador, String periodo) {
    String sql = "SELECT COALESCE(SUM(monto), 0) as total FROM Adelanto " +
                 "WHERE id_trabajador = ? AND periodo_descuento = ? AND deuda = 'PENDIENTE'";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idTrabajador);
        stmt.setString(2, periodo);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                
                //aqui pregunta, si es que el "total" es nulo o no, si es q no es nulo el codigo agarra como bigDecimal el total extraido de la bd
                //sino devuelve tmb pero en big Decimal 0 por errores, y esto se usa en el pago mannnager
                return rs.getBigDecimal("total") != null ? rs.getBigDecimal("total") : BigDecimal.ZERO;
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener total de deuda por periodo: " + e.getMessage());
    }
    return BigDecimal.ZERO;
}


public List<Adelanto> obtenerPendientesPorTrabajadorYPeriodoDescuento(int idTrabajador, String periodo) {
    List<Adelanto> adelantos = new ArrayList<>();
    String sql = "SELECT * FROM Adelanto WHERE id_trabajador = ? AND periodo_descuento = ? AND deuda = 'PENDIENTE' ORDER BY fecha_adelanto DESC";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, idTrabajador);
        stmt.setString(2, periodo);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                adelantos.add(mapearResultSet(rs));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener adelantos por periodo_descuento: " + e.getMessage());
    }
    return adelantos;
}





    /**
     * Mapea un ResultSet a un objeto Adelanto.
     * @param rs ResultSet de la consulta
     * @return Objeto Adelanto
     * @throws SQLException Si hay error al acceder a los datos
     */
    private Adelanto mapearResultSet(ResultSet rs) throws SQLException {
        Adelanto adelanto = new Adelanto();
        adelanto.setIdAdelanto(rs.getInt("id_adelanto"));
        adelanto.setIdTrabajador(rs.getInt("id_trabajador"));
        adelanto.setFechaAdelanto(rs.getDate("fecha_adelanto").toLocalDate());
        adelanto.setMonto(rs.getBigDecimal("monto"));
        adelanto.setPeriodoDescuento(rs.getString("periodo_descuento"));
        adelanto.setEstado(rs.getString("estado"));
        adelanto.setDeuda(rs.getString("deuda"));
        return adelanto;
    }
}  