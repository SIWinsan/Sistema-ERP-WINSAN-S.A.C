package com.winsan.service;

import com.winsan.dao.ProveedorDAO;
import com.winsan.model.Proveedor;
import java.sql.SQLException;
import java.util.List;

public class ProveedorManager {
    public ProveedorDAO proveedorDAO;

    public ProveedorManager() throws SQLException {
        this.proveedorDAO = new ProveedorDAO();
    }

    // VALIDAR Y REGISTRAR NUEVO PROVEEDOR
    public boolean registrarProveedor(Proveedor proveedor) {
        if (!validarProveedor(proveedor)) {
            return false;
        }

        // Validar documento único
        if (proveedorDAO.existeDocumento(proveedor.getDocumento())) {
            throw new IllegalArgumentException("El documento " + proveedor.getDocumento() + " ya está registrado.");
        }

        // Aplicar reglas de negocio para doble rol
        aplicarReglasDobleRol(proveedor);

        return proveedorDAO.insertarProveedor(proveedor);
    }

    // VALIDAR Y ACTUALIZAR PROVEEDOR
    public boolean actualizarProveedor(Proveedor proveedor) {
        if (!validarProveedor(proveedor)) {
            return false;
        }

        // Validar que el documento no esté duplicado (excluyendo el propio proveedor)
        Proveedor existente = proveedorDAO.obtenerProveedorPorDocumento(proveedor.getDocumento());
        if (existente != null && existente.getId() != proveedor.getId()) {
            throw new IllegalArgumentException("El documento " + proveedor.getDocumento() + " ya está registrado por otro proveedor.");
        }

        // Aplicar reglas de negocio para doble rol
        aplicarReglasDobleRol(proveedor);

        return proveedorDAO.actualizarProveedor(proveedor);
    }
    
    // VALIDACIONES BÁSICAS DEL PROVEEDOR
    private boolean validarProveedor(Proveedor proveedor) {
        if (proveedor.getNombre() == null || proveedor.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }

        if (proveedor.getDocumento() == null || proveedor.getDocumento().trim().isEmpty()) {
            throw new IllegalArgumentException("El documento (RUC/DNI) es obligatorio.");
        }

        if (proveedor.getTipo() == null || proveedor.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de proveedor es obligatorio.");
        }

        // Validar formato de documento según tipo
        if (!validarFormatoDocumento(proveedor.getDocumento(), proveedor.getTipo())) {
            throw new IllegalArgumentException("Formato de documento inválido para el tipo de proveedor.");
        }

        return true;
    }

    // VALIDAR FORMATO DE DOCUMENTO SEGÚN TIPO
    private boolean validarFormatoDocumento(String documento, String tipo) {
        if (documento == null) return false;

        // Para CLIENTE (puede ser DNI o RUC)
        if ("CLIENTE".equalsIgnoreCase(tipo)) {
            return documento.matches("\\d{8}") || documento.matches("\\d{11}");
        }
        // Para otros tipos (debe ser RUC)
        else {
            return documento.matches("\\d{11}");
        }
    }

    // REGLAS DE NEGOCIO PARA DOBLE ROL (PROVEEDOR/CLIENTE)
    private void aplicarReglasDobleRol(Proveedor proveedor) {
        // Si es CLIENTE, automáticamente se marca como esCliente = true
        if ("CLIENTE".equalsIgnoreCase(proveedor.getTipo())) {
            proveedor.setEsCliente(true);
        }

        // Si no es CLIENTE pero tiene esCliente = true, validar consistencia
        if (proveedor.isEsCliente() && !"CLIENTE".equalsIgnoreCase(proveedor.getTipo())) {
            // Permitir doble rol (ej: proveedor de MATERIAL que también es cliente)
            System.out.println("Proveedor con doble rol: " + proveedor.getNombre());
        }
    }

    // CAMBIAR ESTADO DEL PROVEEDOR
    public boolean cambiarEstadoProveedor(int id, String nuevoEstado) {
        Proveedor proveedor = proveedorDAO.obtenerProveedorPorId(id);
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado.");
        }

        if (!esEstadoValido(nuevoEstado)) {
            throw new IllegalArgumentException("Estado inválido: " + nuevoEstado);
        }

        proveedor.setEstado(nuevoEstado);
        return proveedorDAO.actualizarProveedor(proveedor);
    }

    private boolean esEstadoValido(String estado) {
        return "ACTIVO".equalsIgnoreCase(estado) || 
               "OBSERVADO".equalsIgnoreCase(estado) || 
               "INACTIVO".equalsIgnoreCase(estado);
    }

    // OBTENER PROVEEDORES POR TIPO
    public List<Proveedor> obtenerProveedoresPorTipo(String tipo) {
        if (!esTipoValido(tipo)) {
            throw new IllegalArgumentException("Tipo de proveedor inválido: " + tipo);
        }
        return proveedorDAO.listarProveedoresPorTipo(tipo.toUpperCase());
    }

    private boolean esTipoValido(String tipo) {
        return "MATERIAL".equalsIgnoreCase(tipo) || 
               "SERVICIO".equalsIgnoreCase(tipo) || 
               "SUBCONTRATO".equalsIgnoreCase(tipo) || 
               "CLIENTE".equalsIgnoreCase(tipo);
    }

    // OBTENER PROVEEDORES POR ESTADO
    public List<Proveedor> obtenerProveedoresPorEstado(String estado) {
        if (!esEstadoValido(estado)) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
        return proveedorDAO.listarProveedoresPorEstado(estado.toUpperCase());
    }

    // OBTENER TODOS LOS PROVEEDORES
    public List<Proveedor> obtenerTodosProveedores() {
        return proveedorDAO.listarTodosProveedores();
    }

    // OBTENER PROVEEDOR POR ID
    public Proveedor obtenerProveedor(int id) {
        return proveedorDAO.obtenerProveedorPorId(id);
    }

    // VERIFICAR SI UN PROVEEDOR EXISTE
    public boolean existeProveedor(int id) {
        return proveedorDAO.obtenerProveedorPorId(id) != null;
    }

    // OBTENER PROVEEDORES QUE SON CLIENTES
    public List<Proveedor> obtenerProveedoresClientes() {
        List<Proveedor> todos = proveedorDAO.listarTodosProveedores();
        return todos.stream()
                .filter(Proveedor::isEsCliente)
                .toList();
    }
}