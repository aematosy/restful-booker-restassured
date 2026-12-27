# Restful Booker — REST Assured E2E API Automation

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.0-00A300?style=for-the-badge)
![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8%2B-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![ExtentReports](https://img.shields.io/badge/Report-ExtentReports%20HTML-1E88E5?style=for-the-badge)

Suite completa de automatización de pruebas **API REST End-to-End** para [Restful Booker](https://restful-booker.herokuapp.com), desarrollada con **Java 21**, **REST Assured**, **JUnit 5**, **AssertJ**, **JSON Schema Validator**, **Datafaker** y **ExtentReports** (reporte HTML autocontenido con logs completos de cada `Request` / `Response`).

---

## Aspectos destacados

- **Cobertura integral (17 tests):** Health Check, Autenticación, CRUD completo, Filtros, Pruebas negativas/seguridad (`403`, `404`), Contratos JSON Schema y Flujo E2E completo.
- **Arquitectura modular limpia:** `Clients` → `Config / Specs` → `Models (Java Records)` → `Data Factory` → `Tests` → `Report Filter`.
- **Validación de contratos (JSON Schema):** validación estricta de respuestas `POST /booking` y `GET /booking/{id}`.
- **Cleanup automático:** `BaseTest` rastrea cada `bookingid` creado y lo elimina en `@AfterEach` para mantener limpio el entorno.
- **Datos dinámicos:** generación de reservas aleatorias con **Datafaker** para evitar colisiones entre ejecuciones.
- **Reporte HTML interactivo autocontenido:** **ExtentReports** (tema oscuro) con categorías por `@Tag`, duración, estado y payload JSON de cada request/response capturado vía `ExtentRestAssuredFilter`.
- **Preparado para redes corporativas:** soporte opcional de `relaxed.https=true` para entornos con inspección TLS (ej. Zscaler).

---

## Arquitectura

```mermaid
flowchart LR
    Tests["JUnit 5 Tests\n(E2E, CRUD, Negative, Schema, Smoke)"] --> Base["BaseTest\n(Auth cache + Cleanup)"]
    Tests --> Clients["API Clients\n(Ping, Auth, Booking)"]
    Clients --> Spec["SpecFactory\n(BaseURI, Timeouts, Headers)"]
    Spec --> Filter["ExtentRestAssuredFilter\n(Req/Res Logger)"]
    Filter --> Report["ExtentReports HTML\n(target/reports/extent-report.html)"]
    Tests --> Data["BookingDataFactory\n(Datafaker)"]
    Tests --> Schemas["JSON Schemas\n(booking, booking-response)"]
```

```text
restful-booker-restassured/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/automation/booker/
    │   │   ├── client/          # PingClient, AuthClient, BookingClient
    │   │   ├── config/          # ConfigManager, SpecFactory
    │   │   ├── data/            # BookingDataFactory (Datafaker)
    │   │   ├── models/          # Java Records (Auth*, Booking*)
    │   │   └── report/          # ExtentManager, ExtentRestAssuredFilter
    │   └── resources/
    │       └── config.properties
    └── test/
        ├── java/com/automation/booker/
        │   ├── base/            # BaseTest (token cache + cleanup automático)
        │   ├── extensions/      # ExtentTestExtension (JUnit 5)
        │   └── tests/
        │       ├── HealthCheckTest.java     # @Tag("smoke")
        │       ├── AuthTest.java            # @Tag("smoke"), @Tag("negative")
        │       ├── BookingCrudTest.java     # @Tag("smoke"), @Tag("regression")
        │       ├── BookingNegativeTest.java # @Tag("negative")
        │       ├── BookingSchemaTest.java   # @Tag("contract")
        │       └── BookingE2ETest.java      # @Tag("e2e")
        └── resources/
            ├── schemas/
            │   ├── booking-schema.json
            │   └── booking-response-schema.json
            └── logback-test.xml
```

---

## Cobertura de pruebas (17 tests)

| Suite | Tags | Endpoints / Escenarios validados |
| :--- | :--- | :--- |
| `HealthCheckTest` | `smoke` | `GET /ping` → `201 Created` |
| `AuthTest` | `smoke`, `negative` | `POST /auth` válido (`token`) e inválido (`Bad credentials`) |
| `BookingCrudTest` | `smoke`, `regression` | `GET /booking`, `POST /booking`, `GET /booking/{id}`, filtro `firstname`/`lastname`, `PUT /booking/{id}`, `PATCH /booking/{id}`, `DELETE /booking/{id}` + verificación `404` |
| `BookingNegativeTest` | `negative` | `GET` inexistente (`404`), `PUT`/`PATCH`/`DELETE` sin token (`403`), `DELETE` con token inválido (`403`) |
| `BookingSchemaTest` | `contract` | Validación JSON Schema para `POST /booking` (`BookingResponse`) y `GET /booking/{id}` (`Booking`) |
| `BookingE2ETest` | `e2e` | Ciclo completo: `Ping → Auth → Create → Get → Filter → PUT → PATCH → Delete → Verify 404` |

---

## Requisitos

- **Java JDK 21+**
- **Apache Maven 3.8+**
- Acceso a `https://restful-booker.herokuapp.com`

---

## Instalación y ejecución

```bash
git clone https://github.com/aematosy/restful-booker-restassured.git
cd restful-booker-restassured

# Ejecutar suite completa
mvn clean test
```

### Ejecución por tags (`@Tag`)

```bash
mvn test -Dgroups=smoke
mvn test -Dgroups=e2e
mvn test -Dgroups=regression
mvn test -Dgroups=negative
mvn test -Dgroups=contract
mvn test -Dgroups="smoke | e2e"
```

### Ejecutar una suite específica

```bash
mvn test -Dtest=BookingE2ETest
```

### Configuración dinámica (CLI o variables de entorno)

| Propiedad Maven (`-D`) | Variable de entorno | Valor por defecto |
| :--- | :--- | :--- |
| `base.url` | `BOOKER_BASE_URL` | `https://restful-booker.herokuapp.com` |
| `auth.username` | `BOOKER_USERNAME` | `admin` (demo público) |
| `auth.password` | `BOOKER_PASSWORD` | `password123` (demo público) |
| `http.timeout.ms` | `BOOKER_TIMEOUT_MS` | `15000` |
| `relaxed.https` | `BOOKER_RELAXED_HTTPS` | `false` |
| `report.path` | `BOOKER_REPORT_PATH` | `target/reports/extent-report.html` |

### Redes corporativas con proxy TLS (ej. Zscaler)

Si tu red realiza inspección TLS y Java arroja `PKIX path building failed`, lo recomendable es importar el certificado raíz en el `cacerts` del JDK. Para ejecuciones locales temporales puedes usar:

```bash
mvn clean test -Drelaxed.https=true
```

---

## Reporte HTML

Tras ejecutar las pruebas se genera automáticamente un reporte HTML autocontenido en:

```text
target/reports/extent-report.html
```

Para abrirlo en macOS:

```bash
open target/reports/extent-report.html
```

Incluye dashboard de métricas, filtro por categoría/tag, tiempos de respuesta y el **detalle completo de cada Request/Response HTTP y JSON**.
