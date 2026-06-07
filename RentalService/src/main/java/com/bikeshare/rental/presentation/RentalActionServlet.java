/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.presentation;

/**
 *
 * @author bnuevo
 */


import com.bikeshare.rental.model.DetalleServicio;
import com.bikeshare.rental.model.Domicilio;
import com.bikeshare.rental.model.Factura;
import com.bikeshare.rental.model.Servicio;
import com.bikeshare.rental.service.RentalService;
import com.bikeshare.rental.service.ServiceException;
import com.bikeshare.rental.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

/**
 * PUT /api/rentals-action/{id}/devolucion   → RQ-39
 * PUT /api/rentals-action/{id}/cambio       → RQ-40
 * PUT /api/rentals-action/{id}/cancelar     → RQ-47
 * POST /api/rentals-action/{id}/accesorio   → RQ-48
 * POST /api/rentals-action/{id}/domicilio   → RQ-49
 * POST /api/rentals-action/{id}/pagar       → RQ-46
 */
@WebServlet("/api/rentals-action/*")
public class RentalActionServlet extends HttpServlet {

    private final RentalService service = new RentalService();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCors(res);
        res.setStatus(HttpServletResponse.SC_OK);
    }

    private void setCors(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String pathInfo = req.getPathInfo(); // ej: /5/devolucion
        try {
            String[] parts = pathInfo.substring(1).split("/");
            int idServicio = Integer.parseInt(parts[0]);
            String accion  = parts.length > 1 ? parts[1] : "";

            Map<String, Object> body = JsonUtil.readBody(req);
            int idCliente = Integer.parseInt(body.get("idCliente").toString());

            switch (accion) {
                case "devolucion": {
                    // RQ-39
                    Servicio s = service.registrarDevolucion(idServicio, idCliente);
                    JsonUtil.writeJson(res, 200, JsonUtil.ok("Devolucion registrada", s));
                    break;
                }
                case "cambio": {
                    // RQ-40
                    int nuevaBici = Integer.parseInt(body.get("nuevaBicicleta").toString());
                    Servicio s = service.cambiarBicicleta(idServicio, idCliente, nuevaBici);
                    JsonUtil.writeJson(res, 200, JsonUtil.ok("Bicicleta cambiada exitosamente", s));
                    break;
                }
                case "cancelar": {
                    // RQ-47
                    service.cancelarAlquiler(idServicio, idCliente);
                    JsonUtil.writeJson(res, 200, JsonUtil.ok("Alquiler cancelado", null));
                    break;
                }
                default:
                    JsonUtil.writeError(res, 400, "Accion no reconocida: " + accion);
            }

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException | NullPointerException e) {
            JsonUtil.writeError(res, 400, "Datos invalidos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String pathInfo = req.getPathInfo();
        try {
            String[] parts = pathInfo.substring(1).split("/");
            int idServicio = Integer.parseInt(parts[0]);
            String accion  = parts.length > 1 ? parts[1] : "";

            Map<String, Object> body = JsonUtil.readBody(req);
            int idCliente = Integer.parseInt(body.get("idCliente").toString());

            switch (accion) {
                case "accesorio": {
                    // RQ-48
                    int idAccesorio    = Integer.parseInt(body.get("idAccesorio").toString());
                    int cantidad       = Integer.parseInt(body.get("cantidad").toString());
                    int precioUnitario = Integer.parseInt(body.get("precioUnitario").toString());
                    DetalleServicio d = service.agregarAccesorio(idServicio, idCliente,
                            idAccesorio, cantidad, precioUnitario);
                    JsonUtil.writeJson(res, 201, JsonUtil.ok("Accesorio agregado", d));
                    break;
                }
                case "domicilio": {
                    // RQ-49
                    String direccion = body.get("direccion").toString();
                    Domicilio dom = service.solicitarDomicilio(idServicio, idCliente, direccion);
                    JsonUtil.writeJson(res, 201, JsonUtil.ok("Domicilio solicitado", dom));
                    break;
                }
                case "pagar": {
                    // RQ-46
                    String metodoPago  = body.get("metodoPago").toString();
                    BigDecimal total   = new BigDecimal(body.get("total").toString());
                    Integer idPromocion = body.get("idPromocion") != null
                            ? Integer.parseInt(body.get("idPromocion").toString()) : null;
                    Factura f = service.pagarAlquiler(idServicio, idCliente,
                            metodoPago, total, idPromocion);
                    JsonUtil.writeJson(res, 201, JsonUtil.ok("Pago registrado", f));
                    break;
                }
                default:
                    JsonUtil.writeError(res, 400, "Accion no reconocida: " + accion);
            }

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException | NullPointerException e) {
            JsonUtil.writeError(res, 400, "Datos invalidos");
        }
    }
}
