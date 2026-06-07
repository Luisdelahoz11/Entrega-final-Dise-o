# Reservation Service — BikeShare

Microservicio de gestión de reservas. Cubre RQ-41, RQ-42, RQ-43, RQ-44, RQ-18, RQ-19.

---

## Requisitos
- Java 11+
- Apache Tomcat 9 o 10
- PostgreSQL 13+
- NetBeans (Maven project)

---

## Configuración de base de datos

1. Crea la base de datos en PostgreSQL:
   ```sql
   CREATE DATABASE reservation_db;
   ```

2. Ejecuta el script:
   ```
   src/main/resources/database.sql
   ```

3. Ajusta tus credenciales en:
   ```
   src/main/java/com/bikeshare/reservation/config/DatabaseConfig.java
   ```
   ```java
   private static final String URL      = "jdbc:postgresql://localhost:5432/reservation_db";
   private static final String USER     = "postgres";
   private static final String PASSWORD = "tu_contraseña";
   ```

---

## Abrir en NetBeans

1. File → Open Project → selecciona la carpeta `ReservationService`
2. NetBeans detecta automáticamente el pom.xml
3. Click derecho → Build (descarga dependencias Maven)
4. Click derecho → Run (despliega en Tomcat)

---

## Endpoints

### Base URL
```
http://localhost:8080/ReservationService/api
```

---

### RQ-41 — Crear reserva (Cliente)
```
POST /api/reservations
Content-Type: application/json

{
  "clientId": 1,
  "bikeId": 101,
  "dateFrom": "2026-06-10T08:00:00",
  "dateTo":   "2026-06-10T18:00:00",
  "totalPrice": 45000
}
```

---

### RQ-42 — Cancelar reserva (Cliente)
```
DELETE /api/reservations-cancel/{id}?clientId={clientId}
```

---

### RQ-43 — Historial de reservas del cliente
```
GET /api/reservations/client/{clientId}
```

---

### RQ-44 — Agregar accesorio a reserva
```
POST /api/reservations-accessories/{reservationId}?clientId={clientId}
Content-Type: application/json

{
  "accessoryName": "casco",
  "quantity": 1
}
```

---

### RQ-18 — Listar reservas activas (Admin)
```
GET /api/reservations/active
```

---

### RQ-19 — Cancelar reserva con descripción (Admin)
```
PUT /api/reservations-cancel/{id}
Content-Type: application/json

{
  "cancelReason": "La bicicleta presentó una falla mecánica grave. Disculpe el inconveniente."
}
```

---

## Estructura del proyecto

```
ReservationService/
├── pom.xml
└── src/main/
    ├── java/com/bikeshare/reservation/
    │   ├── config/
    │   │   └── DatabaseConfig.java       ← conexión PostgreSQL
    │   ├── model/
    │   │   ├── Reservation.java
    │   │   └── ReservationAccessory.java
    │   ├── repository/
    │   │   └── ReservationRepository.java ← SQL / JDBC
    │   ├── service/
    │   │   ├── ReservationService.java    ← lógica de negocio
    │   │   └── ServiceException.java
    │   ├── presentation/
    │   │   ├── ReservationServlet.java    ← GET y POST /reservations
    │   │   ├── CancelReservationServlet.java ← DELETE y PUT cancel
    │   │   └── AccessoryServlet.java     ← POST accesorios
    │   └── util/
    │       └── JsonUtil.java             ← helpers JSON
    ├── resources/
    │   └── database.sql                  ← script de BD
    └── webapp/
        └── WEB-INF/
            └── web.xml
```

---

## Notas sobre comunicación con otros microservicios

Cuando el equipo tenga los demás servicios listos, en `ReservationService.java` están marcados los puntos de integración:

- **Bike Service**: verificar disponibilidad real (actualmente se valida por conflicto en BD propia)
- **Notification Service**: enviar email al cliente cuando admin cancela (marcado con comentario en `cancelByAdmin`)
- **Payment Service**: procesar anticipos
- **Rental Service**: convertir reserva en alquiler activo
