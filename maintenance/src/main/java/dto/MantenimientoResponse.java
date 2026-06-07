/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

import java.util.List;

/**
 * ================================================================
 * MantenimientoResponse.java - DTO
 * ================================================================
 * Objeto que se convierte a JSON y se devuelve en los GET
 * de mantenimientos. Incluye datos de la bicicleta y el mecánico
 * para que el cliente no necesite hacer llamadas extra.
 *
 * Ejemplo del JSON devuelto:
 * {
 *   "idMantenimiento": 5,
 *   "idBicicleta": 31,
 *   "modeloBicicleta": "Sirrus",
 *   "colorBicicleta": "Roja",
 *   "tipoBicicleta": "urbana",
 *   "idEmpleado": 12,
 *   "observaciones": "Revisión técnico-mecánica antes de activar",
 *   "resultado": "En proceso",
 *   "fechaInicio": "2026-05-20",
 *   "fechaFin": null,
 *   "repuestos": [
 *     { "idRepuesto": 7, "nombre": "Cable de freno", "cantidad": 2 }
 *   ]
 * }
 * ================================================================
 */
public class MantenimientoResponse {

    private int     idMantenimiento;
    private int     idBicicleta;
    private String  modeloBicicleta;
    private String  colorBicicleta;
    private String  tipoBicicleta;
    private String  estadoOperativoBicicleta;

    private int     idEmpleado;

    private String  observaciones;
    private String  resultado;       // Pendiente | En proceso | Finalizado
    private String  fechaInicio;
    private String  fechaFin;        // null mientras siga abierto
    private String  fechaCreacion;

    // Lista de repuestos usados en este mantenimiento (tabla detallemantenimiento)
    private List<DetalleMantenimientoDTO> repuestos;

    public MantenimientoResponse() {}

    // ── Getters y Setters ─────────────────────────────────────────

    public int getIdMantenimiento() { return idMantenimiento; }
    public void setIdMantenimiento(int idMantenimiento) { this.idMantenimiento = idMantenimiento; }

    public int getIdBicicleta() { return idBicicleta; }
    public void setIdBicicleta(int idBicicleta) { this.idBicicleta = idBicicleta; }

    public String getModeloBicicleta() { return modeloBicicleta; }
    public void setModeloBicicleta(String modeloBicicleta) { this.modeloBicicleta = modeloBicicleta; }

    public String getColorBicicleta() { return colorBicicleta; }
    public void setColorBicicleta(String colorBicicleta) { this.colorBicicleta = colorBicicleta; }

    public String getTipoBicicleta() { return tipoBicicleta; }
    public void setTipoBicicleta(String tipoBicicleta) { this.tipoBicicleta = tipoBicicleta; }

    public String getEstadoOperativoBicicleta() { return estadoOperativoBicicleta; }
    public void setEstadoOperativoBicicleta(String estadoOperativoBicicleta) {
        this.estadoOperativoBicicleta = estadoOperativoBicicleta;
    }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public List<DetalleMantenimientoDTO> getRepuestos() { return repuestos; }
    public void setRepuestos(List<DetalleMantenimientoDTO> repuestos) { this.repuestos = repuestos; }

    // ── Clase interna: un repuesto dentro de un mantenimiento ────────────────
    public static class DetalleMantenimientoDTO {
        private int    idRepuesto;
        private String nombre;
        private int    cantidad;
        private String descripcion;

        public DetalleMantenimientoDTO() {}

        public int getIdRepuesto() { return idRepuesto; }
        public void setIdRepuesto(int idRepuesto) { this.idRepuesto = idRepuesto; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    }
}
