package com.winsan.service;

import com.winsan.dao.BeneficiarioDAO;
import com.winsan.model.Beneficiario;
import java.util.List;

/**
 * Manager para la gestión de la lógica de negocio de Beneficiarios.
 */
public class BeneficiarioManager {
    private final BeneficiarioDAO beneficiarioDAO;

    public BeneficiarioManager() {
        this.beneficiarioDAO = new BeneficiarioDAO();
    }

    /**
     * Registra un nuevo beneficiario.
     */
    public int registrarBeneficiario(int idSeguroVidaLey,String dni, String nombres, 
                                    String apellidos, String parentesco, 
                                    double porcentaje) {
        if (!validarDatos(nombres, apellidos, parentesco, porcentaje)) {
            return -1;
        }

        Beneficiario beneficiario = new Beneficiario(idSeguroVidaLey, dni,nombres, apellidos, parentesco, porcentaje);
        return beneficiarioDAO.insertar(beneficiario);
    }

    /**
     * Obtiene beneficiarios por seguro.
     * @param idSeguro
     * @return 
     */
    public List<Beneficiario> obtenerBeneficiariosPorSeguro(int idSeguro) {
        return beneficiarioDAO.obtenerPorSeguro(idSeguro);
    }

    /**
     * Elimina un beneficiario.
     */
    public boolean eliminarBeneficiario(int id) {
        return beneficiarioDAO.eliminar(id);
    }

    /**
     * Valida los datos del beneficiario.
     */
    private boolean validarDatos(String nombres, String apellidos, 
                                String parentesco, double porcentaje) {
        if (nombres == null || nombres.trim().isEmpty()) {
            System.err.println("Nombres del beneficiario requeridos");
            return false;
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            System.err.println("Apellidos del beneficiario requeridos");
            return false;
        }

        if (parentesco == null || parentesco.trim().isEmpty()) {
            System.err.println("Parentesco del beneficiario requerido");
            return false;
        }

        if (porcentaje <= 0 || porcentaje > 100) {
            System.err.println("Porcentaje debe estar entre 0 y 100");
            return false;
        }

        return true;
    }
}