/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.dao;

import com.winsan.model.NumeroPedido;
import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author COMPUTER
 */
public class NumeroPedidoDAO {

    private DatabaseConnection dbConnection;

    public NumeroPedidoDAO(DatabaseConnection dbConnection) {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int ingresar(NumeroPedido np) throws SQLException {
        String sql = "INSERT INTO numero_pedido_servicio (id_cotizacion,numero_parte,porcentaje, monto, fecha_creacion, estado,fecha_pago, observacion) VALUES (?,?,?,?,?,?,?,?)";

        try (Connection conn = dbConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            stmt.setInt(1, np.getIdCotizacion());
            stmt.setInt(2, np.getNumeroParte());
            stmt.setBigDecimal(3, np.getPorcentaje());
            stmt.setBigDecimal(4, np.getMonto());
            stmt.setDate(5, Date.valueOf(np.getFechaCreacion()));
            stmt.setString(6, np.getEstado());
            if (np.getFechaPago() != null) {
                stmt.setDate(7, Date.valueOf(np.getFechaPago()));
            } else {
                stmt.setNull(7, java.sql.Types.DATE);
            }
            stmt.setString(8, np.getObservacion());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }

            }

        } catch (SQLException ex) {
            Logger.error("[DAO] Error al insertar a la base de datos" + ex.getMessage());
        }
        return -1;
    }

    public List<NumeroPedido> listarTodos() throws SQLException {

        List<NumeroPedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM numero_pedido_servicio";

        try (Connection conn = dbConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {

                    lista.add(mapearResulSet(rs));
                }

            }

        } catch (SQLException ex) {
            Logger.info("[DAO] Error al listar los numeros de pedido en la base de datos: " + ex.getMessage());
        }
        return lista;
    }

    public boolean actualizar(NumeroPedido np) throws SQLException {
        String sql = "UPDATE numero_pedido_servicio SET id_cotizacion = ? ,"
                + "id_cotizacion = ?,"
                + "numero_parte = ?,"
                + "porcentaje = ?,"
                + "monto = =?,"
                + "fecha_creacion = ?,"
                + "estado= ?,"
                + "fecha_pago= ?,"
                + "observacion = ?"
                + "WHERE id_pedido = ?";

        try (Connection conn = dbConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, np.getIdCotizacion());
            stmt.setInt(2, np.getNumeroParte());
            stmt.setBigDecimal(3, np.getPorcentaje());
            stmt.setBigDecimal(4, np.getMonto());
            stmt.setDate(5, Date.valueOf(np.getFechaCreacion()));
            stmt.setString(6, np.getEstado());

            if (np.getFechaPago() != null) {
                stmt.setDate(7, Date.valueOf(np.getFechaPago()));
            } else {
                stmt.setNull(7, java.sql.Types.DATE);
            }

            stmt.setString(8, np.getObservacion());
            stmt.setInt(9, np.getIdPedido());

            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException ex) {
            Logger.error("[DAO] Error al actualizar en la base de datos: " + ex.getMessage());
        }
        return false;
    }
public boolean marcarComoPagado(int id) throws SQLException {

    String sql = "UPDATE numero_pedido_servicio SET estado = 'PAGADO' WHERE id_pedido = ?";

    try (Connection conn = dbConnection.getConnection()){
         PreparedStatement stmt = conn.prepareStatement(sql) ;

        stmt.setInt(1, id);

        return stmt.executeUpdate() > 0;
    }
    catch(SQLException ex){
        Logger.error("[DAO] Error al marcar como pagados en la base de datos: " + ex.getMessage());
    }
    return false;
}


    
    public NumeroPedido obtenerPorId(int idPedido) throws SQLException{
        String sql = "SELECT * FROM numero_pedido_servicio WHERE id_pedido = ?";
        try(Connection conn = dbConnection.getConnection()){
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, idPedido);
            
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    return mapearResulSet(rs);
                }
            }
        }catch(SQLException ex){
            Logger.error("[DAO] Error al buscar por id de servicio: " + ex.getMessage());
        }
        return null;
    }
    
    public boolean eliminarPorId(int idPedido) throws SQLException {
        String sql = "DELETE FROM numero_pedido_servicio WHERE id_pedido = ?";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPedido);
            return stmt.executeUpdate() > 0;
        }
    }

    public NumeroPedido mapearResulSet(ResultSet rs) throws SQLException {
        NumeroPedido np = new NumeroPedido();
        np.setIdPedido(rs.getInt("id_pedido"));
        np.setIdCotizacion(rs.getInt("id_cotizacion"));
        np.setNumeroParte(rs.getInt("numero_parte"));
        np.setPorcentaje(rs.getBigDecimal("porcentaje"));
        np.setMonto(rs.getBigDecimal("monto"));

        Date fechaCrea = rs.getDate("fecha_creacion");

        if (fechaCrea != null) {
            np.setFechaCreacion(fechaCrea.toLocalDate());
        }

        np.setEstado(rs.getString("estado"));

        Date fechaPag = rs.getDate("fecha_pago");
        if (fechaPag != null) {
            np.setFechaPago(fechaPag.toLocalDate());
        }

        np.setObservacion(rs.getString("observacion"));

        return np;

    }

    public List<NumeroPedido> buscarPorCotizacion(int idCotizacion) throws SQLException {
        List<NumeroPedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM numero_pedido_servicio WHERE id_cotizacion = ? ORDER BY numero_parte";

        try (Connection conn = dbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCotizacion);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResulSet(rs));
                }
            }
        }

        return lista;
    }

}
