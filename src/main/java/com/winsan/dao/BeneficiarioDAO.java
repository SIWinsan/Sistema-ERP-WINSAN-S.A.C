package com.winsan.dao;

import com.winsan.model.Beneficiario;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de Beneficiarios de Seguros de Vida Ley.
 */
public class BeneficiarioDAO {
    private DatabaseConnection dbConnection;

    public BeneficiarioDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un beneficiario (con transacción externa).
     */
    public int insertar(Beneficiario beneficiario, Connection conn) throws SQLException {
        String sql = "INSERT INTO Beneficiario (id_seguro_vida_ley,dni, nombres, apellidos, parentesco, porcentaje) " +
                     "VALUES (?, ?, ?, ?, ?,?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, beneficiario.getIdSeguroVidaLey());
            stmt.setString(2, beneficiario.getDni());
            stmt.setString(3, beneficiario.getNombres());
            stmt.setString(4, beneficiario.getApellidos());
            stmt.setString(5, beneficiario.getParentesco());
            stmt.setDouble(6, beneficiario.getPorcentaje());
           
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Inserta un beneficiario (sin transacción externa).
     */
    public int insertar(Beneficiario beneficiario) {
        try (Connection conn = dbConnection.getConnection()) {
            return insertar(beneficiario, conn);
        } catch (SQLException e) {
            System.err.println("Error al insertar beneficiario: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Obtiene beneficiarios por seguro.
     */
    public List<Beneficiario> obtenerPorSeguro(int idSeguro) {
        List<Beneficiario> beneficiarios = new ArrayList<>();
        String sql = "SELECT * FROM Beneficiario WHERE id_seguro_vida_ley = ? ORDER BY id_beneficiario";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idSeguro);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    beneficiarios.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener beneficiarios por seguro: " + e.getMessage());
        }
        return beneficiarios;
    }

    /**
     * Elimina beneficiarios por seguro (con transacción externa).
     */
    public boolean eliminarPorSeguro(int idSeguro, Connection conn) throws SQLException {
        String sql = "DELETE FROM Beneficiario WHERE id_seguro_vida_ley = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idSeguro);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un beneficiario por ID.
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Beneficiario WHERE id_beneficiario = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar beneficiario: " + e.getMessage());
            return false;
        }
    }
    
    
  public List<Beneficiario> cargarporid(int idSeguroVidaLey) throws SQLException {

    List<Beneficiario> bene = new ArrayList<>();

    String sql = 
        "SELECT b.id_seguro_vida_ley, b.dni, b.nombres, b.apellidos, b.parentesco, b.porcentaje " +
        "FROM beneficiario b " +
        "WHERE b.id_seguro_vida_ley = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idSeguroVidaLey);

        try (ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Beneficiario bn = new Beneficiario();

                bn.setIdSeguroVidaLey(rs.getInt("id_seguro_vida_ley"));
                bn.setDni(rs.getString("dni"));
                bn.setNombres(rs.getString("nombres"));
                bn.setApellidos(rs.getString("apellidos"));
                bn.setParentesco(rs.getString("parentesco"));
                bn.setPorcentaje(rs.getInt("porcentaje"));
                Logger.info("Cargando datos: " + bn.getIdSeguroVidaLey() + 
                        "\n" + bn.getDni()+
                        "\n" + bn.getNombres()+ 
                        "\n" + bn.getApellidos()+
                        "\n" + bn.getParentesco() + 
                        "\n" + bn.getPorcentaje()
                        
                );
                bene.add(bn);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error al cargar beneficiarios: " + e.getMessage());
    }

    return bene;
}


    /**
     * Mapea ResultSet a objeto Beneficiario.
     */
    private Beneficiario mapearResultSet(ResultSet rs) throws SQLException {
        Beneficiario beneficiario = new Beneficiario();
        beneficiario.setIdBeneficiario(rs.getInt("id_beneficiario"));
        beneficiario.setIdSeguroVidaLey(rs.getInt("id_seguro_vida_ley"));
        beneficiario.setDni(rs.getString("dni"));
        beneficiario.setNombres(rs.getString("nombres"));
        beneficiario.setApellidos(rs.getString("apellidos"));
        beneficiario.setParentesco(rs.getString("parentesco"));
        beneficiario.setPorcentaje(rs.getDouble("porcentaje"));
        return beneficiario;
    }
}