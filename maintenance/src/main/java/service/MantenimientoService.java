package service;

import dto.MantenimientoResponse;
import exception.ServiceException;
import model.Mantenimiento;
import model.Novedad;
import repository.MantenimientoRepository;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class MantenimientoService {

    private final MantenimientoRepository repo = new MantenimientoRepository();
    private final WarehouseClient warehouse = new WarehouseClient();

    public void agregarRepuesto(int idMantenimiento, int idEmpleado,
                                 int idRepuesto, int cantidad, String token) throws ServiceException {
        boolean ok = warehouse.solicitarRepuesto(idRepuesto, idEmpleado, idMantenimiento, cantidad, token);
        if (!ok) {
            throw new ServiceException("No se pudo obtener el repuesto del almacén (stock insuficiente o error)", 409);
        }
        // Si el warehouse dio OK, el detallemantenimiento ya lo registra el warehouse
    }

    public List<MantenimientoResponse> listar(String filtro) throws ServiceException {
        try {
            return repo.listar(filtro);
        } catch (SQLException e) {
            throw new ServiceException("Error al listar mantenimientos: " + e.getMessage(), 500);
        }
    }

    public MantenimientoResponse buscarPorId(int id) throws ServiceException {
        try {
            MantenimientoResponse m = repo.buscarPorId(id);
            if (m == null) throw new ServiceException("Mantenimiento no encontrado", 404);
            return m;
        } catch (SQLException e) {
            throw new ServiceException("Error al buscar mantenimiento: " + e.getMessage(), 500);
        }
    }

    // token: JWT del mecánico — se pasa al Repository para llamar al bike-service
    public int crear(int idBicicleta, int idEmpleado, String observaciones, String token) throws ServiceException {
        if (idBicicleta <= 0 || idEmpleado <= 0)
            throw new ServiceException("idBicicleta e idEmpleado son requeridos", 400);

        // Verificar que la bicicleta existe en el bike-service antes de crear
        com.google.gson.JsonObject bici = BikeServiceClient.obtenerBicicleta(idBicicleta);
        if (bici == null)
            throw new ServiceException("La bicicleta con id " + idBicicleta +
                " no existe o el bike-service no está disponible", 404);

        // Verificar que no esté Ocupada o Retirada
        String estadoActual = bici.get("estadoOperativo").getAsString();
        if ("Ocupada".equals(estadoActual))
            throw new ServiceException("No se puede crear un mantenimiento para una bicicleta Ocupada", 409);
        if ("Retirada".equals(estadoActual))
            throw new ServiceException("No se puede crear un mantenimiento para una bicicleta Retirada", 409);

        try {
            Mantenimiento m = new Mantenimiento();
            m.setIdBicicleta(idBicicleta);
            m.setIdEmpleado(idEmpleado);
            m.setFechaInicio(new Date(System.currentTimeMillis()));
            m.setObservaciones(observaciones);
            m.setResultado("Pendiente");
            int id = repo.crear(m, token);
            if (id == -1) throw new ServiceException("No se pudo crear el mantenimiento", 500);
            return id;
        } catch (SQLException e) {
            throw new ServiceException("Error al crear mantenimiento: " + e.getMessage(), 500);
        }
    }

    // token: JWT del mecánico — se pasa al Repository para llamar al bike-service
    public void terminar(int idMantenimiento, int idEmpleado,
                          String observaciones, String token) throws ServiceException {
        if (idMantenimiento <= 0 || idEmpleado <= 0)
            throw new ServiceException("Parámetros inválidos", 400);
        try {
            boolean ok = repo.terminar(idMantenimiento, idEmpleado, observaciones, token);
            if (!ok)
                throw new ServiceException("No se pudo terminar el mantenimiento (ya finalizado o no existe)", 409);
        } catch (SQLException e) {
            throw new ServiceException("Error al terminar mantenimiento: " + e.getMessage(), 500);
        }
    }

    public List<MantenimientoResponse> listarInspecciones() throws ServiceException {
        try {
            return repo.listarInspecciones();
        } catch (SQLException e) {
            throw new ServiceException("Error al listar inspecciones: " + e.getMessage(), 500);
        }
    }

    public List<Novedad> listarNovedades(int idUsuario) throws ServiceException {
        try {
            return repo.listarNovedades(idUsuario);
        } catch (SQLException e) {
            throw new ServiceException("Error al listar novedades: " + e.getMessage(), 500);
        }
    }

    public int crearNovedad(int idUsuario, String titulo, String descripcion) throws ServiceException {
        if (descripcion == null || descripcion.isBlank())
            throw new ServiceException("La descripción es requerida", 400);
        try {
            Novedad n = new Novedad();
            n.setIdUsuario(idUsuario);
            n.setTitulo(titulo);
            n.setDescripcion(descripcion);
            int id = repo.crearNovedad(n);
            if (id == -1) throw new ServiceException("No se pudo crear la novedad", 500);
            return id;
        } catch (SQLException e) {
            throw new ServiceException("Error al crear novedad: " + e.getMessage(), 500);
        }
    }

    public void editarNovedad(int idNovedad, int idUsuario,
                               String titulo, String descripcion) throws ServiceException {
        if (descripcion == null || descripcion.isBlank())
            throw new ServiceException("La descripción es requerida", 400);
        try {
            boolean ok = repo.editarNovedad(idNovedad, idUsuario, titulo, descripcion);
            if (!ok) throw new ServiceException("Novedad no encontrada o sin permiso", 404);
        } catch (SQLException e) {
            throw new ServiceException("Error al editar novedad: " + e.getMessage(), 500);
        }
    }

    public void eliminarNovedad(int idNovedad, int idUsuario) throws ServiceException {
        try {
            boolean ok = repo.eliminarNovedad(idNovedad, idUsuario);
            if (!ok) throw new ServiceException("Novedad no encontrada o sin permiso", 404);
        } catch (SQLException e) {
            throw new ServiceException("Error al eliminar novedad: " + e.getMessage(), 500);
        }
    }
}