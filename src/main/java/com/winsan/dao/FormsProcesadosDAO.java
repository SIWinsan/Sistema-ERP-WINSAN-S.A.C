/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.dao;

import com.winsan.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author COMPUTER
 */
public class FormsProcesadosDAO {
    
    private DatabaseConnection dbConnection;

    public FormsProcesadosDAO( ) {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    
    public boolean yaProcesado(String idForm) throws SQLException {

        String sql = "SELECT 1 FROM forms_procesados WHERE id_form=?";

        try(Connection cn = dbConnection.getConnection();
            PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setString(1,idForm);

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }

    public void marcarProcesado(String idForm) throws SQLException {

        String sql = "INSERT INTO forms_procesados(id_form) VALUES(?)";

        try(Connection cn = dbConnection.getConnection();
            PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setString(1,idForm);
            ps.executeUpdate();
        }
    }

    
}
