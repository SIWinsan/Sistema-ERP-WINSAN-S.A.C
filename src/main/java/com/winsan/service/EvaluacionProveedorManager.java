package com.winsan.service;

import com.winsan.dao.EvaluacionProveedorDAO;
import com.winsan.dao.ProveedorDAO;
import com.winsan.model.EvaluacionProveedor;
import com.winsan.model.Proveedor;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EvaluacionProveedorManager {
    public EvaluacionProveedorDAO evaluacionDAO;
    private ProveedorDAO proveedorDAO;

    public EvaluacionProveedorManager() throws SQLException {
        this.evaluacionDAO = new EvaluacionProveedorDAO();
        this.proveedorDAO = new ProveedorDAO();
    }

    // REGISTRAR NUEVA EVALUACIÓN CON VALIDACIONES
    public boolean registrarEvaluacion(EvaluacionProveedor evaluacion) {
        if (!validarEvaluacion(evaluacion)) {
            return false;
        }

        // Calcular puntaje total automáticamente
        evaluacion.calcularPuntajeTotal();

        // Programar siguiente evaluación (6 meses por defecto)
        if (evaluacion.getSiguienteEvaluacion() == null) {
            LocalDate siguienteEvaluacion = evaluacion.getFechaEvaluacion().plusMonths(6);
            evaluacion.setSiguienteEvaluacion(siguienteEvaluacion);
        }

        return evaluacionDAO.insertarEvaluacion(evaluacion);
    }

    // VALIDACIONES DE LA EVALUACIÓN
    private boolean validarEvaluacion(EvaluacionProveedor evaluacion) {
        if (evaluacion.getProveedorId() <= 0) {
            throw new IllegalArgumentException("ID de proveedor inválido.");
        }

        // Verificar que el proveedor exista
        Proveedor proveedor = proveedorDAO.obtenerProveedorPorId(evaluacion.getProveedorId());
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado.");
        }

        if (evaluacion.getFechaEvaluacion() == null) {
            throw new IllegalArgumentException("Fecha de evaluación es obligatoria.");
        }

        if (evaluacion.getFechaEvaluacion().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de evaluación no puede ser futura.");
        }

        if (!esPuntajeValido(evaluacion.getCalidad()) || 
            !esPuntajeValido(evaluacion.getCumplimiento()) || 
            !esPuntajeValido(evaluacion.getPrecio())) {
            throw new IllegalArgumentException("Los puntajes deben estar entre 1 y 5.");
        }

        if (evaluacion.getEvaluador() == null || evaluacion.getEvaluador().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del evaluador es obligatorio.");
        }

        return true;
    }

    private boolean esPuntajeValido(int puntaje) {
        return puntaje >= 1 && puntaje <= 5;
    }

    // ACTUALIZAR EVALUACIÓN EXISTENTE
    public boolean actualizarEvaluacion(EvaluacionProveedor evaluacion) {
        if (!validarEvaluacion(evaluacion)) {
            return false;
        }

        // Recalcular puntaje total
        evaluacion.calcularPuntajeTotal();

        return evaluacionDAO.actualizarEvaluacion(evaluacion);
    }

    // PROGRAMAR REEVALUACIÓN AUTOMÁTICA
    public boolean programarReevaluacion(int evaluacionId, int meses) {
        if (meses <= 0) {
            throw new IllegalArgumentException("El número de meses debe ser mayor a 0.");
        }

        EvaluacionProveedor evaluacion = evaluacionDAO.obtenerEvaluacionPorId(evaluacionId);
        if (evaluacion == null) {
            throw new IllegalArgumentException("Evaluación no encontrada.");
        }

        LocalDate nuevaFecha = evaluacion.getFechaEvaluacion().plusMonths(meses);
        evaluacion.setSiguienteEvaluacion(nuevaFecha);

        return evaluacionDAO.actualizarEvaluacion(evaluacion);
    }

    // OBTENER EVALUACIONES PENDIENTES DE REEVALUACIÓN
    public List<EvaluacionProveedor> obtenerEvaluacionesPendientes() {
        return evaluacionDAO.listarEvaluacionesPendientes();
    }

    // OBTENER HISTORIAL DE EVALUACIONES DE UN PROVEEDOR
   public List<EvaluacionProveedor> obtenerHistorialEvaluaciones(Integer proveedorId) {
    if (proveedorId == null || proveedorId <= 0) {
        return evaluacionDAO.listarTodas();
    }
    return evaluacionDAO.listarEvaluacionesPorProveedor(proveedorId);
}


    // OBTENER LA ÚLTIMA EVALUACIÓN DE UN PROVEEDOR
    public EvaluacionProveedor obtenerUltimaEvaluacion(int proveedorId) {
        return evaluacionDAO.obtenerUltimaEvaluacion(proveedorId);
    }

    // CALCULAR PROMEDIO DE UN PROVEEDOR
    public double calcularPromedioProveedor(int proveedorId) {
        return evaluacionDAO.obtenerPromedioProveedor(proveedorId);
    }

    // GENERAR REPORTE COMPARATIVO DE PROVEEDORES
    public void generarReporteComparativo() {
        List<Object[]> ranking = evaluacionDAO.obtenerRankingProveedores();
        
        System.out.println("=== REPORTE COMPARATIVO DE PROVEEDORES ===");
        System.out.println("Ranking | Proveedor | Tipo | Promedio | Evaluaciones");
        System.out.println("----------------------------------------------");
        
        int rank = 1;
        for (Object[] row : ranking) {
            String nombre = (String) row[1];
            String tipo = (String) row[2];
            double promedio = (Double) row[3];
            int evaluaciones = (Integer) row[4];
            
            System.out.printf("%-6d | %-20s | %-10s | %-6.2f | %-2d%n", 
                            rank++, nombre, tipo, promedio, evaluaciones);
        }
    }

    // OBTENER PROVEEDORES POR RANGO DE PUNTAJE
    public List<Object[]> obtenerProveedoresPorRango(double min, double max) {
        List<Object[]> ranking = evaluacionDAO.obtenerRankingProveedores();
        return ranking.stream()
                .filter(row -> {
                    double promedio = (Double) row[3];
                    return promedio >= min && promedio <= max;
                })
                .toList();
    }

    // CLASIFICAR PROVEEDORES POR CATEGORÍA
    public void clasificarProveedores() {
        List<Object[]> ranking = evaluacionDAO.obtenerRankingProveedores();
        
        System.out.println("=== CLASIFICACIÓN DE PROVEEDORES ===");
        for (Object[] row : ranking) {
            String nombre = (String) row[1];
            double promedio = (Double) row[3];
            String categoria = obtenerCategoria(promedio);
            
            System.out.printf("%-20s: %-8s (%.2f)%n", nombre, categoria, promedio);
        }
    }

    private String obtenerCategoria(double promedio) {
        if (promedio >= 4.5) return "EXCELENTE";
        if (promedio >= 4.0) return "MUY BUENO";
        if (promedio >= 3.5) return "BUENO";
        if (promedio >= 3.0) return "REGULAR";
        if (promedio >= 2.0) return "DEFICIENTE";
        return "CRÍTICO";
    }

    // ACTUALIZAR ESTADO DEL PROVEEDOR BASADO EN EVALUACIONES
    public boolean actualizarEstadoProveedor(int proveedorId) {
        double promedio = calcularPromedioProveedor(proveedorId);
        Proveedor proveedor = proveedorDAO.obtenerProveedorPorId(proveedorId);
        
        if (proveedor == null) return false;
        
        String nuevoEstado;
        if (promedio >= 4.0) {
            nuevoEstado = "ACTIVO";
        } else if (promedio >= 3.0) {
            nuevoEstado = "OBSERVADO";
        } else {
            nuevoEstado = "INACTIVO";
        }
        
        proveedor.setEstado(nuevoEstado);
        return proveedorDAO.actualizarProveedor(proveedor);
    }
}