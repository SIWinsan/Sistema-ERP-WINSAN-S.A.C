package com.winsan.dao;

import com.winsan.model.Cotizaciones;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CotizacionesDAO {

    private final DatabaseConnection dbConnection;

    public CotizacionesDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // ================= INSERTAR =================
    public int insertar(Cotizaciones c) {

        String sql = "INSERT INTO cotizaciones(num_cotizacion, id_trabajador, fecha_cotizacion, monto_neto, link) VALUES (?,?,?,?,?)";

        try (Connection con = dbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNum_cotizacion());
            ps.setInt(2, c.getId_trabajador());
            ps.setDate(3, Date.valueOf(c.getFecha_cotizacion()));
            ps.setBigDecimal(4, c.getMonto_neto());
            ps.setString(5, c.getLink());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException ex) {
            Logger.error("[DAO] Error al insertar cotización: " + ex.getMessage());
        }

        return -1;
    }

    // ================= LISTADO BÁSICO =================
    public List<Cotizaciones> listarBasico() {

        List<Cotizaciones> lista = new ArrayList<>();
        String sql = "SELECT id_cotizacion, num_cotizacion FROM cotizaciones ORDER BY id_cotizacion DESC";

        try (Connection con = dbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cotizaciones c = new Cotizaciones();
                c.setId_cotizacion(rs.getInt("id_cotizacion"));
                c.setNum_cotizacion(rs.getString("num_cotizacion"));
                lista.add(c);
            }

        } catch (SQLException ex) {
            Logger.error("[DAO] Error al listar cotizaciones básicas: " + ex.getMessage());
        }

        return lista;
    }

    // ================= OBTENER POR ID =================
    public Cotizaciones obtenerPorId(int id) {

        Cotizaciones c = null;
        String sql = "SELECT * FROM cotizaciones WHERE id_cotizacion=?";

        try (Connection con = dbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c = mapear(rs);
                }
            }

        } catch (SQLException ex) {
            Logger.error("[DAO] Error al obtener cotización por ID: " + ex.getMessage());
        }

        return c;
    }

    // ================= ACTUALIZAR =================
    public void actualizar(Cotizaciones c) {

        String sql = "UPDATE cotizaciones SET num_cotizacion=?, id_trabajador=?, fecha_cotizacion=?, monto_neto=?, link=? WHERE id_cotizacion=?";

        try (Connection con = dbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getNum_cotizacion());
            ps.setInt(2, c.getId_trabajador());
            ps.setDate(3, Date.valueOf(c.getFecha_cotizacion()));
            ps.setBigDecimal(4, c.getMonto_neto());
            ps.setString(5, c.getLink());
            ps.setInt(6, c.getId_cotizacion());

            ps.executeUpdate();

        } catch (SQLException ex) {
            Logger.error("[DAO] Error al actualizar cotización: " + ex.getMessage());
        }
    }

    public boolean marcarComoPagado(int id) throws SQLException {

    String sql = "UPDATE numero_pedido_servicio SET estado = 'PAGADO' WHERE id = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, id);

        return stmt.executeUpdate() > 0;
    }
}

    
    public boolean eliminar(int idCotizacion) throws SQLException{
       String sql = "DELETE FROM cotizaciones WHERE id_cotizacion = ?";
       
       try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, idCotizacion);
            
            
            
            return stmt.executeUpdate() > 0;
       }catch(SQLException ex){
           Logger.error("[DAO] Error al eliminar en la base de datos: " + ex.getMessage());
       }
       return false;
    }
    // ================= MAPEO =================
    private Cotizaciones mapear(ResultSet rs) throws SQLException {

        Cotizaciones c = new Cotizaciones();

        c.setId_cotizacion(rs.getInt("id_cotizacion"));
        c.setNum_cotizacion(rs.getString("num_cotizacion"));
        c.setId_trabajador(rs.getInt("id_trabajador"));
        c.setFecha_cotizacion(rs.getDate("fecha_cotizacion").toLocalDate());
        c.setMonto_neto(rs.getBigDecimal("monto_neto"));
        c.setLink(rs.getString("link"));

        return c;
    }
}
