package service;

import dto.BicicletaResponse;
import dto.CambiarEstadoRequest;
import dto.RegistrarBicicletaRequest;
import exception.ServiceException;
import model.Bicicleta;
import repository.BicicletaRepository;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class BicicletaService {

    private final BicicletaRepository repo = new BicicletaRepository();

    private static final List<String> TIPOS_VALIDOS =
        Arrays.asList("montana", "electrica", "urbana");

    private static final List<String> ESTADOS_OPERATIVOS_VALIDOS =
        Arrays.asList("Disponible", "Ocupada", "En mantenimiento", "Retirada");

    private static final List<String> ESTADOS_VINCULATIVOS_VALIDOS =
        Arrays.asList("Pendiente", "Aceptada", "Rechazada", "no vinculado");

    // ════════════════════════════════════════════════════════════════════════
    // REGISTRAR bicicleta nueva
    // ════════════════════════════════════════════════════════════════════════
    public Bicicleta registrar(RegistrarBicicletaRequest req)
            throws ServiceException, SQLException {

        if (req == null)
            throw new ServiceException("El cuerpo no puede estar vacío", 400);
        if (req.getColor() == null || req.getColor().isBlank())
            throw new ServiceException("El campo 'color' es obligatorio", 400);
        if (req.getModelo() == null || req.getModelo().isBlank())
            throw new ServiceException("El campo 'modelo' es obligatorio", 400);
        if (req.getTipo() == null || req.getTipo().isBlank())
            throw new ServiceException("El campo 'tipo' es obligatorio", 400);
        if (!TIPOS_VALIDOS.contains(req.getTipo()))
            throw new ServiceException(
                "Tipo '" + req.getTipo() + "' no válido. Permitidos: " + TIPOS_VALIDOS, 400);
        if (req.getIdEstacion() <= 0)
            throw new ServiceException("'idEstacion' es obligatorio y debe ser mayor a 0", 400);
        if (!repo.existeEstacion(req.getIdEstacion()))
            throw new ServiceException("La estación con id " + req.getIdEstacion() + " no existe", 404);

        Bicicleta nueva = repo.registrar(
            req.getColor(), req.getModelo(), req.getTipo(),
            req.getIdEstacion(), req.getDireccionImagen(), req.getCreadoPor()
        );

        if (nueva == null)
            throw new ServiceException("No se pudo registrar la bicicleta", 500);

        return nueva;
    }

    // ════════════════════════════════════════════════════════════════════════
    // LISTAR con filtros
    // ════════════════════════════════════════════════════════════════════════
    public List<BicicletaResponse> listar(String tipo, String estadoOperativo,
                                          String estadoVinculativo)
            throws ServiceException, SQLException {

        if (tipo != null && !tipo.isBlank() && !TIPOS_VALIDOS.contains(tipo))
            throw new ServiceException("Filtro 'tipo' inválido. Permitidos: " + TIPOS_VALIDOS, 400);
        if (estadoOperativo != null && !estadoOperativo.isBlank()
                && !ESTADOS_OPERATIVOS_VALIDOS.contains(estadoOperativo))
            throw new ServiceException("Filtro 'estadoOperativo' inválido. Permitidos: " + ESTADOS_OPERATIVOS_VALIDOS, 400);
        if (estadoVinculativo != null && !estadoVinculativo.isBlank()
                && !ESTADOS_VINCULATIVOS_VALIDOS.contains(estadoVinculativo))
            throw new ServiceException("Filtro 'estadoVinculativo' inválido. Permitidos: " + ESTADOS_VINCULATIVOS_VALIDOS, 400);

        return repo.listar(tipo, estadoOperativo, estadoVinculativo);
    }

    // ════════════════════════════════════════════════════════════════════════
    // BUSCAR por ID
    // ════════════════════════════════════════════════════════════════════════
    public BicicletaResponse buscarPorId(int id) throws ServiceException, SQLException {
        if (id <= 0)
            throw new ServiceException("El id debe ser mayor a 0", 400);

        BicicletaResponse bici = repo.buscarPorId(id);
        if (bici == null)
            throw new ServiceException("Bicicleta con id " + id + " no encontrada", 404);
        return bici;
    }

    // ════════════════════════════════════════════════════════════════════════
    // LISTAR DISPONIBLES
    // ════════════════════════════════════════════════════════════════════════
    public List<BicicletaResponse> listarDisponibles(String tipo)
            throws ServiceException, SQLException {

        if (tipo != null && !tipo.isBlank() && !TIPOS_VALIDOS.contains(tipo))
            throw new ServiceException("Tipo inválido. Permitidos: " + TIPOS_VALIDOS, 400);

        return repo.listarDisponibles(tipo);
    }

    // ════════════════════════════════════════════════════════════════════════
    // CAMBIAR ESTADO OPERATIVO
    // Lo puede hacer: ADMIN, MECANICO, y Maintenance Service internamente
    //
    // Reglas:
    //   - Bici Ocupada → no se puede poner en mantenimiento ni retirar
    //   - Bici Retirada → no cambia de estado
    //   - MECÁNICO puede poner: Disponible o En mantenimiento
    //     (no puede poner Retirada ni Ocupada, eso es del sistema)
    // ════════════════════════════════════════════════════════════════════════
    public void cambiarEstadoOperativo(int id, CambiarEstadoRequest req)
            throws ServiceException, SQLException {

        if (req == null || req.getNuevoEstado() == null || req.getNuevoEstado().isBlank())
            throw new ServiceException("El campo 'nuevoEstado' es obligatorio", 400);
        if (!ESTADOS_OPERATIVOS_VALIDOS.contains(req.getNuevoEstado()))
            throw new ServiceException(
                "Estado '" + req.getNuevoEstado() + "' no válido. Permitidos: " + ESTADOS_OPERATIVOS_VALIDOS, 400);

        BicicletaResponse actual = repo.buscarPorId(id);
        if (actual == null)
            throw new ServiceException("Bicicleta con id " + id + " no encontrada", 404);

        // Regla: bici Ocupada no se puede tocar
        if ("Ocupada".equals(actual.getEstadoOperativo())) {
            if ("Retirada".equals(req.getNuevoEstado()))
                throw new ServiceException(
                    "No se puede retirar una bicicleta Ocupada. Espera a que el cliente la devuelva.", 409);
            if ("En mantenimiento".equals(req.getNuevoEstado()))
                throw new ServiceException(
                    "No se puede poner en mantenimiento una bicicleta Ocupada.", 409);
        }

        // Regla: bici Retirada no cambia
        if ("Retirada".equals(actual.getEstadoOperativo()))
            throw new ServiceException(
                "La bicicleta está dada de baja (Retirada). No se puede cambiar su estado.", 409);

        // Regla: para que el mecánico la apruebe, debe estar en 'En mantenimiento'
        // y la puede pasar a 'Disponible' (aprobación) o dejarla en 'En mantenimiento'
        // Solo ADMIN puede ponerla en 'Ocupada' o 'Retirada' directamente
        if ("Ocupada".equals(req.getNuevoEstado())) {
            // Ocupada solo la pone el sistema (rental-service), no manualmente
            throw new ServiceException(
                "El estado 'Ocupada' lo gestiona el sistema automáticamente al crear un alquiler.", 409);
        }

        boolean actualizado = repo.cambiarEstadoOperativo(id, req.getNuevoEstado(), req.getActualizadoPor());
        if (!actualizado)
            throw new ServiceException("No se pudo actualizar el estado operativo", 500);
    }

    // ════════════════════════════════════════════════════════════════════════
    // CAMBIAR ESTADO VINCULATIVO
    // Solo el ADMIN acepta o rechaza bicis de arrendadores.
    //
    // Reglas:
    //   - Solo se puede aceptar/rechazar si está en 'Pendiente'
    //   - Si se RECHAZA → automáticamente se pone operativo en 'Retirada'
    //   - Si se ACEPTA  → operativo queda como está (el mecánico ya lo revisó
    //                     o lo revisará)
    // ════════════════════════════════════════════════════════════════════════
    public void cambiarEstadoVinculativo(int id, CambiarEstadoRequest req)
            throws ServiceException, SQLException {

        if (req == null || req.getNuevoEstado() == null || req.getNuevoEstado().isBlank())
            throw new ServiceException("El campo 'nuevoEstado' es obligatorio", 400);
        if (!ESTADOS_VINCULATIVOS_VALIDOS.contains(req.getNuevoEstado()))
            throw new ServiceException(
                "Estado '" + req.getNuevoEstado() + "' no válido. Permitidos: " + ESTADOS_VINCULATIVOS_VALIDOS, 400);

        BicicletaResponse actual = repo.buscarPorId(id);
        if (actual == null)
            throw new ServiceException("Bicicleta con id " + id + " no encontrada", 404);

        // Solo se puede cambiar el vinculativo si está Pendiente
        if (!"Pendiente".equals(actual.getEstadoVinculativo()))
            throw new ServiceException(
                "Solo se puede aceptar o rechazar una bicicleta que esté en estado 'Pendiente'. " +
                "Estado actual: " + actual.getEstadoVinculativo(), 409);

        boolean actualizado = repo.cambiarEstadoVinculativo(id, req.getNuevoEstado(), req.getActualizadoPor());
        if (!actualizado)
            throw new ServiceException("No se pudo actualizar el estado vinculativo", 500);

        // Si el admin RECHAZA → retirar la bicicleta automáticamente
        if ("Rechazada".equals(req.getNuevoEstado())) {
            repo.cambiarEstadoOperativo(id, "Retirada", req.getActualizadoPor());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // DAR DE BAJA
    // ════════════════════════════════════════════════════════════════════════
    public void darDeBaja(int id, Integer actualizadoPor)
            throws ServiceException, SQLException {

        BicicletaResponse actual = repo.buscarPorId(id);
        if (actual == null)
            throw new ServiceException("Bicicleta con id " + id + " no encontrada", 404);
        if ("Ocupada".equals(actual.getEstadoOperativo()))
            throw new ServiceException(
                "No se puede dar de baja una bicicleta Ocupada. Espera a que el cliente la devuelva.", 409);
        if ("Retirada".equals(actual.getEstadoOperativo()))
            throw new ServiceException("La bicicleta ya está dada de baja.", 409);

        boolean ok = repo.cambiarEstadoOperativo(id, "Retirada", actualizadoPor);
        if (!ok)
            throw new ServiceException("No se pudo dar de baja la bicicleta", 500);
    }

    // ════════════════════════════════════════════════════════════════════════
    // OBTENER UBICACIÓN (para Delivery Service)
    // ════════════════════════════════════════════════════════════════════════
    public BicicletaResponse obtenerUbicacion(int id) throws ServiceException, SQLException {
        if (id <= 0)
            throw new ServiceException("El id debe ser mayor a 0", 400);

        BicicletaResponse bici = repo.buscarPorId(id);
        if (bici == null)
            throw new ServiceException("Bicicleta con id " + id + " no encontrada", 404);
        return bici;
    }

    // ════════════════════════════════════════════════════════════════════════
    // LISTAR PENDIENTES DE INSPECCIÓN (para Maintenance Service)
    // ════════════════════════════════════════════════════════════════════════
    public List<BicicletaResponse> listarPendientesInspeccion() throws SQLException {
        return repo.listarPendientesInspeccion();
    }
}