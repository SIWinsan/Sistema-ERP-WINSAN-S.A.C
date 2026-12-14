/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.service;

import com.winsan.dao.NumeroPedidoDAO;
import com.winsan.model.NumeroPedido;
import com.winsan.util.DatabaseConnection;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author COMPUTER
 */
public class NumeroPedidoManager {
   private NumeroPedidoDAO npdao;

    
    
    public NumeroPedidoManager() {
        this.npdao =  new NumeroPedidoDAO(DatabaseConnection.getInstance());
    }
    
    
    
    
    public int ingresar(NumeroPedido np) throws SQLException{
        return npdao.ingresar(np);
    }
    
    public List<NumeroPedido> mostararTodo() throws SQLException{
        return npdao.listarTodos();
    } 
    
    public List<NumeroPedido> buscarPorCotizacion(int id) throws SQLException{
        return npdao.buscarPorCotizacion(id);
    }
    
    public boolean actualizar(NumeroPedido np) throws SQLException{
            return npdao.actualizar(np);
    }
    
    public boolean eliminar (int id) throws SQLException{
        return npdao.eliminarPorId(id);
    }
     public NumeroPedido obtenerPorId(int id) throws SQLException {
        return npdao.obtenerPorId(id);
    }
     
     public boolean marcarComoPagado(int id) throws SQLException {
    return npdao.marcarComoPagado(id);
}

    
}
