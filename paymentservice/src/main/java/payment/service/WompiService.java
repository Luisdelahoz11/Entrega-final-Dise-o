package payment.service;

import payment.client.WompiClient;
import payment.config.DatabaseConfig;
import payment.util.JsonUtil;
import payment.util.SignatureUtil;

public class WompiService {

    private final WompiClient wompiClient = new WompiClient();

    private String getPublicKey() {
        return DatabaseConfig.getInstance().getProperty(
            "wompi.public.key", "pub_test_dummy"
        );
    }

    public String crearFuentePago(String cardToken, String clientEmail) throws Exception {
        String acceptanceToken = obtenerAcceptanceToken();

        String body = "{"
            + "\"type\":\"CARD\","
            + "\"token\":\"" + cardToken + "\","
            + "\"customer_email\":\"" + clientEmail + "\","
            + "\"acceptance_token\":\"" + acceptanceToken + "\""
            + "}";

        String respuesta = wompiClient.post("/payment_sources", body);

        // La respuesta de Wompi es: { "data": { "id": 123, ... } }
        // el id de la fuente de pago es un número entero
        String paymentSourceId = extraerPaymentSourceId(respuesta);
        if (paymentSourceId == null) {
            throw new RuntimeException(
                "Wompi no devolvió paymentSourceId. Respuesta: " + respuesta
            );
        }
        return paymentSourceId;
    }

    public String crearTransaccion(
        String paymentSourceId,
        long montoCOP,
        String referencia,
        String clientEmail
    ) throws Exception {
        long montoEnCentavos = montoCOP * 100L;
        String firma = SignatureUtil.generarFirmaTransaccion(referencia, montoEnCentavos);
        String acceptanceToken = obtenerAcceptanceToken();

        // CORREGIDO: payment_source_id es número entero en Wompi,
        // pero lo mandamos como número (sin comillas) porque es Long en su API
        String body = "{"
            + "\"amount_in_cents\":"    + montoEnCentavos     + ","
            + "\"currency\":\"COP\","
            + "\"customer_email\":\""  + clientEmail         + "\","
            + "\"reference\":\""       + referencia          + "\","
            + "\"signature\":\""       + firma               + "\","
            + "\"acceptance_token\":\"" + acceptanceToken    + "\","
            + "\"payment_source_id\":" + paymentSourceId     + ","
            + "\"payment_method\":{"
            +     "\"installments\":1"
            + "}"
            + "}";

        return wompiClient.post("/transactions", body);
    }

    public String consultarTransaccion(String wompiTxId) throws Exception {
        return wompiClient.get("/transactions/" + wompiTxId);
    }

    private String obtenerAcceptanceToken() throws Exception {
        String respuesta = wompiClient.getPublic("/merchants/" + getPublicKey());
        // La respuesta tiene: { "data": { "presigned_acceptance": { "acceptance_token": "..." } } }
        String token = JsonUtil.extractString(respuesta, "acceptance_token");
        if (token == null) {
            throw new RuntimeException(
                "No se pudo obtener acceptance_token. Respuesta: " + respuesta
            );
        }
        return token;
    }

    private String extraerPaymentSourceId(String json) {
        // Busca el bloque "data" y extrae el "id" numérico
        int dataIdx = json.indexOf("\"data\"");
        if (dataIdx == -1) return null;
        int braceOpen = json.indexOf("{", dataIdx);
        if (braceOpen == -1) return null;
        String dataSection = json.substring(braceOpen);
        Long id = JsonUtil.extractLong(dataSection, "id");
        return id == null ? null : String.valueOf(id);
    }
}