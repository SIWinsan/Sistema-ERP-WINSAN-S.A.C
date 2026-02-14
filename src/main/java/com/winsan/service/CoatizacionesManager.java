package com.winsan.service;

import com.winsan.dao.CotizacionesDAO;
import com.winsan.model.Cotizaciones;

import java.util.List;

public class CoatizacionesManager {

    private final CotizacionesDAO dao;

    public CoatizacionesManager() {
        dao = new CotizacionesDAO();
    }

    public int ingresar(Cotizaciones c) throws Exception {
        return dao.insertar(c);
    }

    public List<Cotizaciones> listarBasico() throws Exception {
        return dao.listarBasico();
    }

    public Cotizaciones obtenerPorId(int id) throws Exception {
        return dao.obtenerPorId(id);
    }

    public void actualizar(Cotizaciones c) throws Exception {
        dao.actualizar(c);
    }
}
