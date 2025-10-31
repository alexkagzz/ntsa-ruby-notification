# ruby-service (NTSA Notification Service)

A Spring Boot (Java 8) service that:
- Exposes REST endpoints
- Sends SOAP notifications to NTSA (UpdateOrderStatus)
- Ingests batch production events from Oracle via Trigger + Outbox pattern
- Tracks per-card notification attempts and exposes metrics and admin status

## Architecture

 - Trigger + Outbox
  - Oracle trigger on `BATCH` writes to `NTSA_OUTBOX` when `PHYSICAL_STATE` transitions to `CLOSED`.
  - App scheduler polls outbox and populates app tables:
    - `NTSA_NOTIF_BATCH` (one per produced batch)
    - `NTSA_NOTIF_CARD` (one per card in batch)
- Sender
  - A worker claims `PENDING` cards, sends SOAP per card, and marks `SENT` or `FAILED` with retries.
- Observability
  - `/actuator/*` endpoints and Prometheus metrics
  - Admin stats endpoint `/api/ntsa/notifications/stats`

## Requirements
- Java 8 (JDK 1.8)
- Maven 3.8+
- Oracle DB (connectivity + privileges)
- Network access to NTSA SOAP endpoint

## Project layout

- `src/main/java/com/ntsa/rubyservice/config` — SOAP client and config
- `src/main/java/com/ntsa/rubyservice/controller` — REST endpoints
- `src/main/java/com/ntsa/rubyservice/notification` — outbox ingestion, senders, entities, repos
- `src/main/java/com/ntsa/rubyservice/web/dto` — REST DTOs
- `database/create-notification-tables.sql` — Oracle DDL + trigger

## Build

```bash
mvn clean compile
```

Optional: regenerate SOAP sources (only when WSDL is reachable and changed):
```bash
mvn clean compile -Pcodegen
```

## Run

```bash
# Set DB credentials (recommended)
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password

mvn spring-boot:run
```

Server starts on `http://localhost:8080` by default.

## Configuration

Edit `src/main/resources/application.properties`:

- SOAP
  - `ntsa.service.url` — `http://10.110.2.26:8001/NTSANotificationService.svc`
  - `ntsa.service.namespace` — `http://x-infotech.com/instantIssuing/services/`
  - `ntsa.service.action.updateOrderStatus` — SOAPAction for UpdateOrderStatus
- Oracle
  - `spring.datasource.url=jdbc:oracle:thin:@//172.18.12.52:1521/kenyadl`
  - `spring.datasource.username`, `spring.datasource.password`
  - JPA: `spring.jpa.database-platform=org.hibernate.dialect.Oracle12cDialect`
- Schedulers
  - `ntsa.outbox.poll.delay.ms` — default 30000ms
  - `ntsa.notification.send.delay.ms` — default 5000ms
  - `ntsa.notification.send.batch.size` — default 50
  - `ntsa.notification.max.retries` — default 3
- Actuator/Metrics
  - `management.endpoints.web.exposure.include=health,info,metrics,prometheus`
  - `management.endpoints.web.base-path=/actuator`

## Database setup (Oracle)

Run as DBA or privileged user:

- `database/create-notification-tables.sql`
  - Creates `NTSA_OUTBOX`, `NTSA_NOTIF_BATCH`, `NTSA_NOTIF_CARD`
  - Adds trigger on `BATCH` table to insert into outbox when the batch becomes produced

Adjust table/column names in the script if your schema differs (`BATCH.PHYSICAL_STATE`, `BATCH.EXTERNAL_ID`).

Relationship assumptions used by ingestion:
- `REQUEST` rows belong to a `BATCH` via `REQUEST.BATCH_ID`.
- Card lookup builds one `NTSA_NOTIF_CARD` per `REQUEST.EXTERNAL_ID` in the batch. The ingestion flow first resolves all `REQUEST.EXTERNAL_ID` for the given batch, then queries details per request:

```sql
-- Resolve request ids for a batch external id
select r.EXTERNAL_ID
from REQUEST r
where r.BATCH_ID in (
    select b.EXTERNAL_ID
    from BATCH b
    where b.EXTERNAL_ID = :batchExternalId
);

-- Then for each request external id, fetch card details
select EXTERNAL_ID as ORDER_ID, d.PHYSICAL_STATE as STATUS, CHIP_SN as CSN, CARD_BODY_NUMBER as CBN, REJECTION as MESSAGE
from REQUEST r
inner join DOCUMENT d on r.DOCUMENT_ID = d.ID
where r.EXTERNAL_ID = :requestExternalId;
```

## Endpoints

- Health: `GET /api/ntsa/health`
- Notify (current DTO): `POST /api/ntsa/notification`
  - Body example:
    ```json
    {
      "orderId": "2191088",
      "status": "PRODUCED",
      "csn": "0119D819894FA988",
      "cbn": "002883556",
      "message": ""
    }
    ```
- Admin stats: `GET /api/ntsa/notifications/stats`
  - Aggregated counts for outbox, batch, and card states
- Metrics/Actuator:
  - `GET /actuator/health`
  - `GET /actuator/metrics`
  - `GET /actuator/prometheus`

### Custom metrics (Prometheus)
- `ntsa.outbox.pending`
- `ntsa.batch.pending`, `ntsa.batch.sending`, `ntsa.batch.done`, `ntsa.batch.failed`
- `ntsa.card.pending`, `ntsa.card.sending`, `ntsa.card.sent`, `ntsa.card.failed`

## Troubleshooting

- SAAJ meta-factory error
  - Ensure dependency exists: `com.sun.xml.messaging.saaj:saaj-impl:1.5.3`
  - We use `RestTemplate` and manual SOAP envelopes; Spring-WS is not required at runtime.
- WSDL codegen timeouts
  - Default build does not require WSDL access (sources checked in).
  - Only run `-Pcodegen` when WSDL is reachable.
- Oracle driver
  - Ensure `ojdbc8` dependency present and DB connectivity (network, credentials).

## Development notes

- Idempotency: unique constraints on batch external id and (batch, order)
- Concurrency: claim pattern updates card state to `SENDING` to prevent duplicates
- Retries: bounded by `ntsa.notification.max.retries`

## License

Internal use. © Your Organization.
