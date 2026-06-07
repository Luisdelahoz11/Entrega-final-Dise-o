package payment.service;

import payment.client.NotificationClient;
import payment.client.RentalClient;
import payment.exception.DuplicateTransactionException;
import payment.factory.DaoFactory;
import payment.model.Promotion;
import payment.model.Transaction;
import payment.repository.LedgerDao;
import payment.repository.TransactionDao;

import java.util.List;
import payment.client.ReservationClient;

public class PaymentService {

    private final WompiService wompiService = new WompiService();
    private final PromotionService promotionService = new PromotionService();
    private final TransactionDao txDao = DaoFactory.getTransactionDao();
    private final LedgerDao ledgerDao = DaoFactory.getLedgerDao();
    private final NotificationClient notificationClient = new NotificationClient();
    private final RentalClient rentalClient = new RentalClient();
    private final ReservationClient reservationClient = new ReservationClient();

    public Transaction procesarCobro(String cardToken, String clientEmail, String clientId,
                                    long montoCOP, String referencia) throws Exception {

        // 1. Evitar cobros duplicados para la misma referencia
        if (txDao.existsApproved(referencia)) {
            throw new DuplicateTransactionException(referencia);
        }

        // 2. Buscar y aplicar promoción aplicable de forma transparente
        long montoFinal = montoCOP;
        String promoCodigo = null;
        Promotion promo = promotionService.encontrarAplicable(clientId, montoCOP);
        if (promo != null) {
            montoFinal = Math.round(montoCOP * (1.0 - promo.getDiscount()));
            promoCodigo = promo.getCode();
        }

        // 3. Crear Token de Pago / Fuente en Wompi
        String paymentSourceId = wompiService.crearFuentePago(cardToken, clientEmail);

        // 4. Crear la transacción contra la fuente de cobro en Wompi
        String wompiRespuesta = wompiService.crearTransaccion(
            paymentSourceId, montoFinal, referencia, clientEmail
        );

        // 5. Extraer campos del JSON retornado por Wompi
        String wompiId = payment.util.JsonUtil.extractString(wompiRespuesta, "id");
        String status = payment.util.JsonUtil.extractString(wompiRespuesta, "status");
        String method = payment.util.JsonUtil.extractString(wompiRespuesta, "payment_method_type");

        // 6. Persistir la transacción localmente
        long txId = txDao.save(
            wompiId, referencia, clientId, clientEmail,
            montoFinal, status, method, promoCodigo
        );

        // 7. Si se aprobó sincrónicamente de forma inmediata, registrar ingresos y notificar
        if ("APPROVED".equals(status)) {
            ledgerDao.saveWithClient(
                "INGRESO",
                referencia,
                montoFinal,
                clientId,
                null, // Se resolverá a nivel de balance del arrendador por Rental asíncronamente
                "Pago alquiler ref: " + referencia
            );
            if (referencia.startsWith("rnt_")) {
                rentalClient.confirmarPago(referencia);
            }
            if (referencia.startsWith("res_")) {
                reservationClient.confirmarPagoReserva(referencia);
            }
            notificationClient.enviarConfirmacionPago(clientEmail, montoFinal);
        }

        return txDao.findById(txId);
    }

    public void procesarCambioEstado(String wompiId, String nuevoStatus, String referencia) throws Exception {
        Transaction tx = txDao.findByWompiId(wompiId);
        if (tx == null) return;

        txDao.updateStatus(wompiId, nuevoStatus);

        if ("APPROVED".equals(nuevoStatus)) {
            ledgerDao.saveWithClient(
                "INGRESO",
                referencia,
                tx.getAmountCOP(),
                tx.getClientId(),
                null,
                "Pago aprobado via webhook ref: " + referencia
            );
            rentalClient.confirmarPago(referencia);
            notificationClient.enviarConfirmacionPago(tx.getClientEmail(), tx.getAmountCOP());

        } else if ("DECLINED".equals(nuevoStatus) || "VOIDED".equals(nuevoStatus)) {
            rentalClient.notificarPagoFallido(referencia);
            notificationClient.enviarPagoFallido(tx.getClientEmail());
        }
        
        if ("APPROVED".equals(nuevoStatus)) {
    ledgerDao.saveWithClient(
        "INGRESO",
        referencia,
        tx.getAmountCOP(),
        tx.getClientId(),
        null,
        "Pago aprobado via webhook ref: " + referencia
    );

    // Si es referencia de alquiler
    if (referencia.startsWith("rnt_")) {
        rentalClient.confirmarPago(referencia);
    }

    // ── NUEVO: Si es referencia de reserva (anticipo) ──
    if (referencia.startsWith("res_")) {
        reservationClient.confirmarPagoReserva(referencia);
    }
    // ─────────────────────────────────────────────────

    notificationClient.enviarConfirmacionPago(tx.getClientEmail(), tx.getAmountCOP());

} else if ("DECLINED".equals(nuevoStatus) || "VOIDED".equals(nuevoStatus)) {

    if (referencia.startsWith("rnt_")) {
        rentalClient.notificarPagoFallido(referencia);
    }

    // ── NUEVO ──
    if (referencia.startsWith("res_")) {
        reservationClient.notificarPagoFallidoReserva(referencia);
    }
    // ──────────

    notificationClient.enviarPagoFallido(tx.getClientEmail());
}
    }
    
    

    public Transaction consultarTransaccion(String transactionId) throws Exception {
        return txDao.findById(Long.parseLong(transactionId));
    }

    public List<Transaction> historialPorCliente(String clientId) throws Exception {
        return txDao.findByClientId(clientId);
    }
}
