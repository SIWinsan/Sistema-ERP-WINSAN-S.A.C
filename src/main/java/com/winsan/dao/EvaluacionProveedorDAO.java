package com.winsan.dao;

import com.winsan.model.EvaluacionProveedor;
import com.winsan.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluacionProveedorDAO {
    private DatabaseConnection dbConnection;

    public EvaluacionProveedorDAO() throws SQLException {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // INSERTAR NUEVA EVALUACIÓN
    public boolean insertarEvaluacion(EvaluacionProveedor evaluacion) {
        String sql = "INSERT INTO evaluaciones_proveedor (proveedor_id, fecha_evaluacion, calidad, cumplimiento, precio, observaciones, evaluador, siguiente_evaluacion) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, evaluacion.getProveedorId());
            stmt.setDate(2, Date.valueOf(evaluacion.getFechaEvaluacion()));
            stmt.setInt(3, evaluacion.getCalidad());
            stmt.setInt(4, evaluacion.getCumplimiento());
            stmt.setInt(5, evaluacion.getPrecio());
            stmt.setString(6, evaluacion.getObservaciones());
            stmt.setString(7, evaluacion.getEvaluador());
            
            if (evaluacion.getSiguienteEvaluacion() != null) {
                stmt.setDate(8, Date.valueOf(evaluacion.getSiguienteEvaluacion()));
            } else {
                stmt.setNull(8, Types.DATE);
            }
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        evaluacion.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar evaluación: " + e.getMessage());
        }
        return false;
    }

    // ACTUALIZAR EVALUACIÓN
    public boolean actualizarEvaluacion(EvaluacionProveedor evaluacion) {
        String sql = "UPDATE evaluaciones_proveedor SET proveedor_id=?, fecha_evaluacion=?, calidad=?, cumplimiento=?, " +
                    "precio=?, observaciones=?, evaluador=?, siguiente_evaluacion=? WHERE id=?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, evaluacion.getProveedorId());
            stmt.setDate(2, Date.valueOf(evaluacion.getFechaEvaluacion()));
            stmt.setInt(3, evaluacion.getCalidad());
            stmt.setInt(4, evaluacion.getCumplimiento());
            stmt.setInt(5, evaluacion.getPrecio());
            stmt.setString(6, evaluacion.getObservaciones());
            stmt.setString(7, evaluacion.getEvaluador());
            
            if (evaluacion.getSiguienteEvaluacion() != null) {
                stmt.setDate(8, Date.valueOf(evaluacion.getSiguienteEvaluacion()));
            } else {
                stmt.setNull(8, Types.DATE);
            }
            
            stmt.setInt(9, evaluacion.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar evaluación: " + e.getMessage());
        }
        return false;
    }

    // ELIMINAR EVALUACIÓN
    public boolean eliminarEvaluacion(int id) {
        String sql = "DELETE FROM evaluaciones_proveedor WHERE id=?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar evaluación: " + e.getMessage());
        }
        return false;
    }

    // OBTENER EVALUACIÓN POR ID
    public EvaluacionProveedor obtenerEvaluacionPorId(int id) {
        String sql = "SELECT * FROM evaluaciones_proveedor WHERE id=?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearEvaluacion(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener evaluación: " + e.getMessage());
        }
        return null;
    }

    // LISTAR EVALUACIONES POR PROVEEDOR
    public List<EvaluacionProveedor> listarEvaluacionesPorProveedor(int proveedorId) {
        List<EvaluacionProveedor> evaluaciones = new ArrayList<>();
        String sql = "SELECT * FROM evaluaciones_proveedor WHERE proveedor_id=? ORDER BY fecha_evaluacion DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proveedorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                evaluaciones.add(mapearEvaluacion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar evaluaciones por proveedor: " + e.getMessage());
        }
        return evaluaciones;
    }

    // LISTAR EVALUACIONES PENDIENTES DE REEVALUACIÓN
    public List<EvaluacionProveedor> listarEvaluacionesPendientes() {
        List<EvaluacionProveedor> evaluaciones = new ArrayList<>();
        String sql = "SELECT * FROM evaluaciones_proveedor WHERE siguiente_evaluacion <= CURDATE() " +
                    "ORDER BY siguiente_evaluacion";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                evaluaciones.add(mapearEvaluacion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar evaluaciones pendientes: " + e.getMessage());
        }
        return evaluaciones;
    }

    // OBTENER PROMEDIO DE PUNTAJE POR PROVEEDOR
    public double obtenerPromedioProveedor(int proveedorId) {
        String sql = "SELECT AVG(puntaje_total) as promedio FROM evaluaciones_proveedor WHERE proveedor_id=?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proveedorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("promedio");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener promedio: " + e.getMessage());
        }
        return 0.0;
    }

    // OBTENER ÚLTIMA EVALUACIÓN POR PROVEEDOR
    public EvaluacionProveedor obtenerUltimaEvaluacion(int proveedorId) {
        String sql = "SELECT * FROM evaluaciones_proveedor WHERE proveedor_id=? ORDER BY fecha_evaluacion DESC LIMIT 1";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proveedorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearEvaluacion(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener última evaluación: " + e.getMessage());
        }
        return null;
    }

    // OBTENER RANKING DE PROVEEDORES POR PUNTAJE
    public List<Object[]> obtenerRankingProveedores() {
        List<Object[]> ranking = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, p.tipo, AVG(ep.puntaje_total) as promedio, COUNT(ep.id) as total_evaluaciones " +
                    "FROM proveedores p LEFT JOIN evaluaciones_proveedor ep ON p.id = ep.proveedor_id " +
                    "GROUP BY p.id, p.nombre, p.tipo " +
                    "ORDER BY promedio DESC";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("tipo"),
                    rs.getDouble("promedio"),
                    rs.getInt("total_evaluaciones")
                };
                ranking.add(row);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ranking: " + e.getMessage());
        }
        return ranking;
    }

    // MÉTODO PRIVADO PARA MAPEAR RESULT SET A OBJETO EVALUACION
    private EvaluacionProveedor mapearEvaluacion(ResultSet rs) throws SQLException {
        EvaluacionProveedor evaluacion = new EvaluacionProveedor();
        evaluacion.setId(rs.getInt("id"));
        evaluacion.setProveedorId(rs.getInt("proveedor_id"));
        evaluacion.setFechaEvaluacion(rs.getDate("fecha_evaluacion").toLocalDate());
        evaluacion.setCalidad(rs.getInt("calidad"));
        evaluacion.setCumplimiento(rs.getInt("cumplimiento"));
        evaluacion.setPrecio(rs.getInt("precio"));
        evaluacion.setObservaciones(rs.getString("observaciones"));
        evaluacion.setPuntajeTotal(rs.getDouble("puntaje_total"));
        evaluacion.setEvaluador(rs.getString("evaluador"));
        
        Date siguienteEval = rs.getDate("siguiente_evaluacion");
        if (siguienteEval != null) {
            evaluacion.setSiguienteEvaluacion(siguienteEval.toLocalDate());
        }
        
        return evaluacion;
    }

    // CONTAR EVALUACIONES POR PROVEEDOR
    public int contarEvaluacionesPorProveedor(int proveedorId) {
        String sql = "SELECT COUNT(*) FROM evaluaciones_proveedor WHERE proveedor_id=?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proveedorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar evaluaciones: " + e.getMessage());
        }
        return 0;
    }
    
    
    public List<EvaluacionProveedor> listarTodas() {
    List<EvaluacionProveedor> evaluaciones = new ArrayList<>();
    String sql = "SELECT * FROM evaluaciones_proveedor ORDER BY fecha_evaluacion DESC";

    try (Connection conn = dbConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

        while (rs.next()) {
            evaluaciones.add(mapearEvaluacion(rs));
        }
    } catch (SQLException e) {
        System.err.println("Error al listar todas las evaluaciones: " + e.getMessage());
    }
    return evaluaciones;
}

}