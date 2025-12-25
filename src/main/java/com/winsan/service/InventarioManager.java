package com.winsan.service;

import com.winsan.dao.EPPDAO;
import com.winsan.dao.AsignacionEPPDAO;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.EPP;
import com.winsan.model.AsignacionEPP;
import com.winsan.model.Trabajador;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Gestor de inventario que maneja la lógica de negocio relacionada con los
 * Equipos de Protección Personal (EPP) y su asignación a trabajadores.
 */
public class InventarioManager {

    private EPPDAO eppDAO;
    private AsignacionEPPDAO asignacionDAO;
    private TrabajadorDAO trabajadorDAO;

    // EPPs requeridos por cargo
    private static final Map<String, String[]> EPP_POR_CARGO = new HashMap<>();

    static {
        EPP_POR_CARGO.put("Mecánico", new String[]{
            "Casco de seguridad", "Lentes de seguridad",
             "Overol", "Sobrelentes", "Tapones de oidos",
            "Candado de bloqueo con llave", "Polo", "Pantalon", "Guantes anticorte", "Guantes Badana",
            "Guantes antimpacto", "Poncho para lluvia", "Botas para lluvia", "Cortaviento", "Zapatos punta de acero",
            "Mangas anticorte", "Chaleco con cinta reflectiva anaranjado", "Chaleco con cinta reflectiva verde",
            "Mascara de media cara","Barbiquejo", "Careta con mica","Chavo"

        });

        EPP_POR_CARGO.put("Soldador", new String[]{
            "Casco de seguridad","Casco de soldador", "Careta de soldar", "Guantes de cuero",
             "Mandil de cuero", "Respirador","Careta con mica",
            "Mascara de media cara", "Escarpines de cuero", "Zapatos punta de acero",
            "Filtro 2097", "Barbiquejo", "Lentes claros", "Lentes Oscuros", "Sobrelentes",
            "Tapones de oidos", "Candado de bloqueo con llave", "Casaca Jean",
            "Polo", "Pantalon", "Guantes anticorte", "Guantes Badana", "Guantes antimpacto",
            "Poncho para lluvia", "Botas para lluvia", "Cortaviento", "Chavo", "Mangas anticorte",
            "Chaleco con cinta reflectiva anaranjado", "Chaleco con cinta reflectiva verde"
        });

        EPP_POR_CARGO.put("Pintor", new String[]{
            "Casco de seguridad", "Lentes de seguridad", "Guantes de nitrilo",
             "Overol desechable", "Respirador","Careta con mica",
            "Cartucho Vapores Organicos 6003", "Sobrelentes", "Tapones de oidos",
            "Candado de bloqueo con llave", "Polo", "Pantalon", "Guantes anticorte", "Guantes Badana",
            "Guantes antimpacto", "Poncho para lluvia", "Botas para lluvia", "Cortaviento", "Mangas anticorte",
            "Zapatos punta de acero", "Mandil de PVC", "Chaleco con cinta reflectiva anaranjado",
            "Mascara de media cara", "Chaleco con cinta reflectiva verde", "Barbiquejo", "Chavo"
        });

        EPP_POR_CARGO.put("Operario", new String[]{
            "Casco de seguridad", "Lentes de seguridad",
             "Sobrelentes", "Tapones de oidos",
            "Candado de bloqueo con llave", "Polo", "Pantalon", "Guantes anticorte", "Guantes Badana",
            "Guantes antimpacto", "Poncho para lluvia", "Botas para lluvia", "Cortaviento", "Zapatos punta de acero",
            "Mangas anticorte", "Chaleco con cinta reflectiva anaranjado", "Chaleco con cinta reflectiva verde",
            "Chavo","Careta con mica",
            "Mascara de media cara", "Barbiquejo"
        });

        EPP_POR_CARGO.put("Ayudante", new String[]{
            "Casco de seguridad",
            "Lentes de seguridad",
            "Overol",
            "Chavo",
            "Sobrelentes",
            "Tapones de oidos",
            "Candado de bloqueo con llave",
            "Polo",
            "Pantalon",
            "Guantes anticorte",
            "Guantes Badana",
            "Guantes antimpacto",
            "Poncho para lluvia",
            "Botas para lluvia",
            "Cortaviento",
            "Zapatos punta de acero",
            "Mangas anticorte",
            "Chaleco con cinta reflectiva anaranjado",
            "Chaleco con cinta reflectiva verde",
            "Mascara de media cara",
            "Casco de soldador",
            "Careta de soldar",
            "Guantes de cuero",
            "Mandil de cuero",
            "Respirador",
            "Escarpines de cuero",
            "Filtro 2097",
            "Barbiquejo",
            "Lentes claros",
            "Lentes Oscuros",
            "Casaca Jean",
            "Guantes de nitrilo",
            "Overol desechable",
            "Cartucho Vapores Organicos 6003",
            "Mandil de PVC",
            "Chaleco reflectivo",
            "Guantes de trabajo",
                "Careta con mica"
        });

        EPP_POR_CARGO.put("Ingeniero de Seguridad", new String[]{
            "Casco de seguridad",
            "Careta con mica",
            "Camisa",
            "Lentes claros",
            "Lentes Oscuros",
            "Zapatos punta de acero",
            "Blusa",
            "Guantes anticorte",
            "Guantes antimpacto",
            "Sobrelentes",
            "Tapones de oidos",
            "Respirador",
            "Mascara de media cara",
            "Polo",
            "Pantalon con cinta reflectiva",
            "Chaleco con cinta reflectiva anaranjado",
            "Chaleco con cinta reflectiva verde",
            "Cortaviento",
            "Poncho para lluvia",
            "Botas para lluvia",
            "Mangas anticorte"
                , "Barbiquejo"
                , "Chavo"
        });

        EPP_POR_CARGO.put("Residente", new String[]{
            "Casco de seguridad",
            "Lentes claros",
            "Lentes Oscuros",
            "Careta con mica",
            "Chaleco reflectivo",
            "Guantes anticorte",
            "Guantes antimpacto",
            "Guantes Badana",
            "Zapatos punta de acero",
            "Sobrelentes",
            "Tapones de oidos",
            "Respirador",
            "Mascara de media cara",
            "Polo",
            "Pantalon",
            "Chaleco con cinta reflectiva anaranjado",
            "Chaleco con cinta reflectiva verde",
            "Cortaviento",
            "Poncho para lluvia",
            "Botas para lluvia",
            "Mangas anticorte", "Barbiquejo"
                , "Chavo"
        });
    }

    public InventarioManager() {
        this.eppDAO = new EPPDAO();
        this.asignacionDAO = new AsignacionEPPDAO();
        this.trabajadorDAO = new TrabajadorDAO();
    }

    /**
     * Entrega EPP a un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @param idEpp ID del EPP
     * @param cantidad Cantidad a entregar
     * @param observaciones Observaciones de la entrega
     * @return true si la entrega fue exitosa
     */
    public boolean entregarEPP(int idTrabajador, int idEpp, int cantidad, String observaciones) {
        // Verificar que el trabajador existe
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
        if (trabajador == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        // Verificar que el EPP existe y tiene stock disponible
        EPP epp = eppDAO.buscarPorId(idEpp);
        if (epp == null) {
            throw new IllegalArgumentException("EPP no encontrado");
        }

        if (epp.getStockDisponible() < cantidad) {
            throw new IllegalStateException("Stock insuficiente. Disponible: " + epp.getStockDisponible());
        }

        // Verificar que el EPP es apropiado para el cargo del trabajador
        if (!esEPPApropiadoParaCargo(epp.getNombre(), trabajador.getCargo())) {
            throw new IllegalStateException("El EPP '" + epp.getNombre() + "' no es apropiado para el cargo '" + trabajador.getCargo() + "'");
        }

        // Crear registro de asignación
        AsignacionEPP asignacion = new AsignacionEPP(
                idTrabajador,
                idEpp,
                LocalDateTime.now(),
                AsignacionEPP.TIPO_ENTREGA,
                cantidad,
                observaciones
        );

        // Insertar asignación
        int idAsignacion = asignacionDAO.insertar(asignacion);
        if (idAsignacion == -1) {
            return false;
        }

        // Actualizar stock del EPP
        epp.setStockDisponible(epp.getStockDisponible() - cantidad);
        return eppDAO.actualizar(epp);
    }

    /**
     * Registra la devolución de EPP por parte de un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @param idEpp ID del EPP
     * @param cantidad Cantidad a devolver
     * @param observaciones Observaciones de la devolución
     * @return true si la devolución fue exitosa
     */
    public boolean devolverEPP(int idTrabajador, int idEpp, int cantidad, String observaciones) {
        // Verificar que el trabajador y EPP existen
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
        if (trabajador == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        EPP epp = eppDAO.buscarPorId(idEpp);
        if (epp == null) {
            throw new IllegalArgumentException("EPP no encontrado");
        }

        // Verificar que el trabajador tiene EPP asignado para devolver
        int cantidadAsignada = obtenerCantidadEPPAsignada(idTrabajador, idEpp);
        if (cantidadAsignada < cantidad) {
            throw new IllegalStateException("El trabajador no tiene suficiente cantidad de este EPP asignado. Asignado: " + cantidadAsignada);
        }

        // Crear registro de devolución
        AsignacionEPP devolucion = new AsignacionEPP(
                idTrabajador,
                idEpp,
                LocalDateTime.now(),
                AsignacionEPP.TIPO_DEVOLUCION,
                cantidad,
                observaciones
        );

        // Insertar devolución
        int idAsignacion = asignacionDAO.insertar(devolucion);
        if (idAsignacion == -1) {
            return false;
        }

        // Actualizar stock del EPP (aumentar stock disponible)
        epp.setStockDisponible(epp.getStockDisponible() + cantidad);
        return eppDAO.actualizar(epp);
    }

    /**
     * Registra el cambio de EPP (devolución del usado y entrega de uno nuevo).
     *
     * @param idTrabajador ID del trabajador
     * @param idEpp ID del EPP
     * @param cantidad Cantidad a cambiar
     * @param observaciones Observaciones del cambio
     * @return true si el cambio fue exitoso
     */
    public boolean cambiarEPP(int idTrabajador, int idEpp, int cantidad, String observaciones) {
        // Verificar que el trabajador y EPP existen
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
        if (trabajador == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        EPP epp = eppDAO.buscarPorId(idEpp);
        if (epp == null) {
            throw new IllegalArgumentException("EPP no encontrado");
        }

        // Verificar que hay stock disponible para el cambio
        if (epp.getStockDisponible() < cantidad) {
            throw new IllegalStateException("Stock insuficiente para el cambio. Disponible: " + epp.getStockDisponible());
        }

        // Verificar que el trabajador tiene EPP asignado para cambiar
        int cantidadAsignada = obtenerCantidadEPPAsignada(idTrabajador, idEpp);
        if (cantidadAsignada < cantidad) {
            throw new IllegalStateException("El trabajador no tiene suficiente cantidad de este EPP asignado. Asignado: " + cantidadAsignada);
        }

        // Crear registro de cambio
        AsignacionEPP cambio = new AsignacionEPP(
                idTrabajador,
                idEpp,
                LocalDateTime.now(),
                AsignacionEPP.TIPO_CAMBIO,
                cantidad,
                observaciones
        );

        // Insertar cambio (no afecta el stock ya que es un intercambio)
        return asignacionDAO.insertar(cambio) != -1;
    }

    /**
     * Obtiene la cantidad de EPP asignada actualmente a un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @param idEpp ID del EPP
     * @return Cantidad neta asignada (entregas + cambios - devoluciones)
     */
    public int obtenerCantidadEPPAsignada(int idTrabajador, int idEpp) {
        List<AsignacionEPP> asignaciones = asignacionDAO.obtenerPorTrabajadorYEPP(idTrabajador, idEpp);

        int cantidadNeta = 0;
        for (AsignacionEPP asignacion : asignaciones) {
            if (asignacion.esEntrega() || asignacion.esCambio()) {
                cantidadNeta += asignacion.getCantidad();
            } else if (asignacion.esDevolucion()) {
                cantidadNeta -= asignacion.getCantidad();
            }
        }

        return Math.max(0, cantidadNeta); // No puede ser negativo
    }

    /**
     * Obtiene todos los EPPs asignados a un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @return Mapa con ID del EPP y cantidad asignada
     */
    public Map<Integer, Integer> obtenerEPPsAsignadosPorTrabajador(int idTrabajador) {
        List<AsignacionEPP> asignaciones = asignacionDAO.obtenerPorTrabajador(idTrabajador);
        Map<Integer, Integer> eppsAsignados = new HashMap<>();

        for (AsignacionEPP asignacion : asignaciones) {
            int idEpp = asignacion.getIdEpp();
            int cantidadActual = eppsAsignados.getOrDefault(idEpp, 0);

            if (asignacion.esEntrega() || asignacion.esCambio()) {
                cantidadActual += asignacion.getCantidad();
            } else if (asignacion.esDevolucion()) {
                cantidadActual -= asignacion.getCantidad();
            }

            if (cantidadActual > 0) {
                eppsAsignados.put(idEpp, cantidadActual);
            } else {
                eppsAsignados.remove(idEpp);
            }
        }

        return eppsAsignados;
    }

    /**
     * Verifica si un EPP es apropiado para un cargo específico.
     *
     * @param nombreEPP Nombre del EPP
     * @param cargo Cargo del trabajador
     * @return true si el EPP es apropiado para el cargo
     */
    public boolean esEPPApropiadoParaCargo(String nombreEPP, String cargo) {
        String[] eppsRequeridos = EPP_POR_CARGO.get(cargo);
        if (eppsRequeridos == null) {
            return true; // Si no hay restricciones definidas, permitir cualquier EPP
        }

        for (String eppRequerido : eppsRequeridos) {
            if (nombreEPP.toLowerCase().contains(eppRequerido.toLowerCase())
                    || eppRequerido.toLowerCase().contains(nombreEPP.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Obtiene los EPPs requeridos para un cargo específico.
     *
     * @param cargo Cargo del trabajador
     * @return Array de nombres de EPPs requeridos
     */
    public String[] getEPPsRequeridosPorCargo(String cargo) {
        return EPP_POR_CARGO.getOrDefault(cargo, new String[0]);
    }

    /**
     * Obtiene EPPs con stock bajo.
     *
     * @return Lista de EPPs con stock bajo
     */
    public List<EPP> obtenerEPPsConStockBajo() {
        return eppDAO.obtenerConStockBajo();
    }

    /**
     * Agrega nuevo stock a un EPP existente.
     *
     * @param idEpp ID del EPP
     * @param cantidadAgregar Cantidad a agregar al stock
     * @return true si la operación fue exitosa
     */
    public boolean agregarStock(int idEpp, int cantidadAgregar) {
        EPP epp = eppDAO.buscarPorId(idEpp);
        if (epp == null) {
            throw new IllegalArgumentException("EPP no encontrado");
        }

        epp.aumentarStock(cantidadAgregar);
        return eppDAO.actualizar(epp);
    }

    /**
     * Crea un nuevo EPP en el inventario.
     *
     * @param epp Objeto EPP a crear
     * @return ID del EPP creado, -1 si hay error
     */
    public int crearEPP(EPP epp) {
        return eppDAO.insertar(epp);
    }

    /**
     * Actualiza un EPP existente.
     *
     * @param epp EPP con datos actualizados
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarEPP(EPP epp) {
        return eppDAO.actualizar(epp);
    }

    /**
     * Obtiene todos los EPPs del inventario.
     *
     * @return Lista de todos los EPPs
     */
    public List<EPP> obtenerTodosLosEPPs() {
        System.out.println("Obteniendo todos los EPPs desde DAO...");
        List<EPP> epps = eppDAO.obtenerTodos();
        System.out.println("EPPs obtenidos: " + epps.size());
        return epps;
    }

    /**
     * Busca EPPs por nombre.
     *
     * @param nombre Nombre a buscar
     * @return Lista de EPPs que coinciden con el nombre
     */
    public List<EPP> buscarEPPsPorNombre(String nombre) {
        return eppDAO.buscarPorNombre(nombre);
    }

    public List<Trabajador> obtenerTrabajadoresActivos() {
        // Implementar usando TrabajadorDAO
        return trabajadorDAO.obtenerActivos();
    }

    public EPP obtenerEPPPorId(int idEpp) {
        return eppDAO.buscarPorId(idEpp);
    }

    public boolean eliminarEPP(int idEpp) {
        return eppDAO.eliminar(idEpp);
    }

    /**
     * Obtiene EPPs con stock disponible.
     *
     * @return Lista de EPPs con stock disponible
     */
    public List<EPP> obtenerEPPsConStockDisponible() {
        System.out.println("=== OBTENIENDO EPPs CON STOCK DISPONIBLE ===");
        List<EPP> epps = eppDAO.obtenerConStockDisponible();
        System.out.println("EPPs con stock disponible encontrados: " + epps.size());

        for (EPP epp : epps) {
            System.out.println(" - " + epp.getNombre() + " (ID: " + epp.getIdEpp()
                    + ", Stock: " + epp.getStockDisponible() + ")");
        }
        System.out.println("============================================");
        return epps;
    }

    /**
     * Obtiene el historial completo de asignaciones
     */
    public List<AsignacionEPP> obtenerHistorialCompleto() {
        return asignacionDAO.obtenerTodas();
    }

    /**
     * Obtiene el historial por trabajador
     */
    public List<AsignacionEPP> obtenerHistorialPorTrabajador(int idTrabajador) {
        return asignacionDAO.obtenerPorTrabajador(idTrabajador);
    }

    /**
     * Obtiene el historial por tipo de movimiento
     */
    public List<AsignacionEPP> obtenerHistorialPorTipo(String tipoMovimiento) {
        return asignacionDAO.obtenerPorTipoMovimiento(tipoMovimiento);
    }

    /**
     * Obtiene el historial por trabajador y tipo de movimiento
     */
  

    /**
     * Obtiene un trabajador por su ID
     */
    public Trabajador obtenerTrabajadorPorId(int idTrabajador) {
        return trabajadorDAO.buscarPorId(idTrabajador);
    }

}
