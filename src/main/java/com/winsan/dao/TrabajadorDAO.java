package com.winsan.dao;

import com.winsan.model.Trabajador;
import com.winsan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
//prueba del git y tanta vaina 
/**
 * Clase DAO (Data Access Object) para la entidad Trabajador.
 * Maneja todas las operaciones CRUD relacionadas con trabajadores.
 */
public class TrabajadorDAO {
    private DatabaseConnection dbConnection;

    public TrabajadorDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo trabajador en la base de datos.
     * @param trabajador Objeto Trabajador a insertar
     * @return ID del trabajador insertado, -1 si hay error
     */
 public int insertar(Trabajador trabajador) {
    String sql = "INSERT INTO Trabajador (dni, nombres, apellidos, cargo, fecha_contratacion, estado, sueldo_base, fecha_fin, device_person_id) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        stmt.setString(1, trabajador.getDni());
        stmt.setString(2, trabajador.getNombres());
        stmt.setString(3, trabajador.getApellidos());
        stmt.setString(4, trabajador.getCargo());
        stmt.setDate(5, Date.valueOf(trabajador.getFechaContratacion()));
        stmt.setString(6, trabajador.getEstado());
        stmt.setBigDecimal(7, trabajador.getSueldoBase());

        if (trabajador.getFechaFin() != null) {
            stmt.setDate(8, Date.valueOf(trabajador.getFechaFin()));
        } else {
            stmt.setNull(8, java.sql.Types.DATE);
        }

        // 🔥 NUEVO CAMPO SENSOR
        if (trabajador.getDevicePersonId() != null) {
            stmt.setInt(9, trabajador.getDevicePersonId());
        } else {
            stmt.setNull(9, java.sql.Types.INTEGER);
        }

        int affectedRows = stmt.executeUpdate();

        if (affectedRows > 0) {
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    trabajador.setIdTrabajador(id);
                    return id;
                }
            }
        }

    } catch (SQLException e) {
        System.err.println("Error al insertar trabajador: " + e.getMessage());
    }

    return -1;
}


    /**
     * Busca un trabajador por su ID.
     * @param id ID del trabajador
     * @return Objeto Trabajador o null si no se encuentra
     */
    public Trabajador buscarPorId(int id) {
        String sql = "SELECT * FROM Trabajador WHERE id_trabajador = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar trabajador por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca un trabajador por su DNI.
     * @param dni DNI del trabajador
     * @return Objeto Trabajador o null si no se encuentra
     */
    public Trabajador buscarPorDni(String dni) {
        String sql = "SELECT * FROM Trabajador WHERE dni = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dni);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar trabajador por DNI: " + e.getMessage());
        }
        return null;
    }
    
    public Trabajador buscarPorDevicePersonId(int devicePersonId) {

    String sql = "SELECT * FROM Trabajador WHERE device_person_id = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, devicePersonId);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mapearResultSet(rs);
            }
        }

    } catch (SQLException e) {
        System.err.println("Error al buscar trabajador por device_person_id: " + e.getMessage());
    }

    return null;
}


    /**
     * Obtiene todos los trabajadores.
     * @return Lista de trabajadores
     */
    public List<Trabajador> obtenerTodos() {
        List<Trabajador> trabajadores = new ArrayList<>();
        String sql = "SELECT * FROM Trabajador ORDER BY apellidos, nombres";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                trabajadores.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los trabajadores: " + e.getMessage());
        }
        return trabajadores;
    }
    
  


    /**
     * Obtiene trabajadores por cargo.
     * @param cargo Cargo a filtrar
     * @return Lista de trabajadores del cargo especificado
     */
    public List<Trabajador> obtenerPorCargo(String cargo) {
        List<Trabajador> trabajadores = new ArrayList<>();
        String sql = "SELECT * FROM Trabajador WHERE cargo = ? ORDER BY apellidos, nombres";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cargo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    trabajadores.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener trabajadores por cargo: " + e.getMessage());
        }
        return trabajadores;
    }
    
    
      public List<Trabajador> obtenerPorCargoInge() {
        List<Trabajador> trabajadores = new ArrayList<>();
        String sql = "SELECT * FROM Trabajador WHERE cargo = ? ORDER BY apellidos, nombres";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "Ingeniero");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    trabajadores.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener trabajadores por cargo: " + e.getMessage());
        }
        return trabajadores;
    }
    

    /**
     * Obtiene trabajadores activos.
     * @return Lista de trabajadores activos
     */
    public List<Trabajador> obtenerActivos() {
        List<Trabajador> trabajadores = new ArrayList<>();
        String sql = "SELECT * FROM Trabajador WHERE estado = 'Activo' ORDER BY apellidos, nombres";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                trabajadores.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener trabajadores activos: " + e.getMessage());
        }
        return trabajadores;
    }

    /**
     * Actualiza un trabajador existente.
     * @param trabajador Objeto Trabajador con los datos actualizados
     * @return true si la actualización fue exitosa
     */
public boolean actualizar(Trabajador trabajador) {

    String sql = "UPDATE Trabajador SET dni = ?, nombres = ?, apellidos = ?, cargo = ?, " +
                 "fecha_contratacion = ?, estado = ?, sueldo_base = ?, fecha_fin = ?, device_person_id = ? " +
                 "WHERE id_trabajador = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, trabajador.getDni());
        stmt.setString(2, trabajador.getNombres());
        stmt.setString(3, trabajador.getApellidos());
        stmt.setString(4, trabajador.getCargo());
        stmt.setDate(5, Date.valueOf(trabajador.getFechaContratacion()));
        stmt.setString(6, trabajador.getEstado());
        stmt.setBigDecimal(7, trabajador.getSueldoBase());

        if (trabajador.getFechaFin() != null) {
            stmt.setDate(8, Date.valueOf(trabajador.getFechaFin()));
        } else {
            stmt.setNull(8, java.sql.Types.DATE);
        }

        // 🔥 NUEVO CAMPO SENSOR
        if (trabajador.getDevicePersonId() != null) {
            stmt.setInt(9, trabajador.getDevicePersonId());
        } else {
            stmt.setNull(9, java.sql.Types.INTEGER);
        }

        stmt.setInt(10, trabajador.getIdTrabajador());

        return stmt.executeUpdate() > 0;

    } catch (SQLException e) {
        System.err.println("Error al actualizar trabajador: " + e.getMessage());
        return false;
    }
}



    /**
     * Elimina un trabajador por su ID.
     * @param id ID del trabajador a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminar(int id) {
    String disableFK = "SET FOREIGN_KEY_CHECKS = 0";
    String deleteSql = "DELETE FROM Trabajador WHERE id_trabajador = ?";
    String enableFK = "SET FOREIGN_KEY_CHECKS = 1";
    
    try (Connection conn = dbConnection.getConnection();
         Statement stmt = conn.createStatement();
         PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
        
        conn.setAutoCommit(false);
        
        // 1. Deshabilitar verificaciones FK
        stmt.execute(disableFK);
        
        // 2. Eliminar el trabajador
        pstmt.setInt(1, id);
        int affectedRows = pstmt.executeUpdate();
        
        // 3. Habilitar verificaciones FK
        stmt.execute(enableFK);
        
        if (affectedRows > 0) {
            conn.commit();
            System.out.println("Trabajador eliminado exitosamente. ID: " + id);
            return true;
        } else {
            conn.rollback();
            System.out.println("No se encontró el trabajador con ID: " + id);
            return false;
        }
        
    } catch (SQLException e) {
        System.err.println("Error SQL al eliminar trabajador: " + e.getMessage());
        return false;
    }
}
    /**
     * Mapea un ResultSet a un objeto Trabajador.
     * @param rs ResultSet de la consulta
     * @return Objeto Trabajador
     * @throws SQLException Si hay error al acceder a los datos
     */
 private Trabajador mapearResultSet(ResultSet rs) throws SQLException {

    Trabajador trabajador = new Trabajador();

    trabajador.setIdTrabajador(rs.getInt("id_trabajador"));
    trabajador.setDni(rs.getString("dni"));
    trabajador.setNombres(rs.getString("nombres"));
    trabajador.setApellidos(rs.getString("apellidos"));
    trabajador.setCargo(rs.getString("cargo"));
    trabajador.setFechaContratacion(rs.getDate("fecha_contratacion").toLocalDate());
    trabajador.setEstado(rs.getString("estado"));
    trabajador.setSueldoBase(rs.getBigDecimal("sueldo_base"));

    Date fechaFinSql = rs.getDate("fecha_fin");
    if (fechaFinSql != null) {
        trabajador.setFechaFin(fechaFinSql.toLocalDate());
    } else {
        trabajador.setFechaFin(null);
    }

    // 🔥 NUEVO CAMPO SENSOR
    trabajador.setDevicePersonId(rs.getObject("device_person_id", Integer.class));

    return trabajador;
}

    
    
    
    
    
}

