# Prueba técnica GCP Fullstack - Back-end

## 1. Descripción

`operational-events-api` es la API REST de la solución de eventos operativos. Permite registrar, consultar, filtrar, resumir y eliminar operaciones generadas desde canales digitales.

La aplicación fue desarrollada con Java 17 y Spring Boot 3, siguiendo una arquitectura por capas:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Spring Data JPA
    ↓
H2 en memoria
```

El servicio fue desplegado de forma independiente en Google Cloud Run y es consumido por el frontend también desplegado en Cloud Run.

### Implementación realizada

- API REST para registrar y consultar eventos operativos.
- Validaciones de entrada con Jakarta Validation.
- Prevención de eventos duplicados por `eventId`.
- Cálculo de créditos, débitos, balance y número de eventos por cuenta.
- Persistencia en memoria con H2.
- Documentación OpenAPI/Swagger.
- Pruebas unitarias de la capa de servicio.
- Manejo centralizado de errores.
- Configuración CORS por variable de entorno.
- Contenerización con Docker.
- Despliegue real en Google Cloud Run.

## 2. Tecnologías usadas

- Java 17.
- Spring Boot 3.5.1.
- Spring Web.
- Spring Data JPA.
- Jakarta Validation.
- H2 Database.
- Spring Boot Actuator.
- Springdoc OpenAPI / Swagger UI.
- JUnit 5.
- Mockito.
- Maven.
- Docker.
- Google Cloud Run.
- Google Cloud Build.
- Google Artifact Registry.
- Google Cloud Logging.

## 3. Cómo ejecutar localmente

### Requisitos

- Java JDK 17.
- Maven 3.9 o superior.
- Un IDE compatible con proyectos Maven, opcional.

Verificar instalaciones:

```cmd
java -version
mvn -version
```

### Opción A: ejecutar desde un IDE

1. Abrir la carpeta raíz del proyecto en IntelliJ IDEA, Eclipse o Spring Tool Suite.
2. Esperar a que Maven descargue las dependencias.
3. Ejecutar la clase:

```text
com.bbva.operationalevents.OperationalEventsApplication
```

Spring Boot iniciará el servidor Tomcat embebido en:

```text
http://localhost:8080
```

### Opción B: ejecutar con Maven

Desde la raíz del proyecto:

```cmd
mvn clean test
mvn spring-boot:run
```

### Opción C: compilar y ejecutar el JAR

Compilar:

```cmd
mvn clean package
```

Ejecutar el artefacto generado:

```cmd
java -jar target\operational-events-api-0.0.1-SNAPSHOT.jar
```

La API quedará disponible en:

```text
http://localhost:8080
```

### Recursos locales

- Health check: `http://localhost:8080/health`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Consola H2: `http://localhost:8080/h2-console`

Configuración H2 local:

```text
JDBC URL: jdbc:h2:mem:eventsdb
Usuario: sa
Contraseña: vacía
```

## 4. Endpoints disponibles

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/events` | Registra un nuevo evento operativo. |
| `GET` | `/events` | Consulta todos los eventos registrados. |
| `GET` | `/events?accountId=ACC-001` | Filtra los eventos por cuenta. |
| `DELETE` | `/events` | Elimina todos los eventos. |
| `DELETE` | `/events/{eventId}` | Elimina un evento por su identificador. |
| `GET` | `/accounts/{accountId}/summary` | Calcula el resumen financiero de una cuenta. |
| `GET` | `/health` | Verifica la disponibilidad de la API. |

### Ejemplo de alta de evento

```json
{
  "eventId": "EVT-001",
  "accountId": "ACC-001",
  "type": "DEBIT",
  "amount": 1000,
  "channel": "WEB",
  "eventTime": "2026-07-13T10:00:00Z"
}
```

### Validaciones principales

- `eventId` es obligatorio y no puede repetirse.
- `accountId` es obligatorio.
- `type` solo acepta `DEBIT` o `CREDIT`.
- `amount` debe ser mayor a cero.
- `channel` solo acepta `WEB`, `APP` o `BRANCH`.
- `eventTime` es obligatorio y debe utilizar formato ISO-8601.
- Una cuenta sin eventos responde `404 Not Found` al consultar su resumen.
- La eliminación de un `eventId` inexistente responde `404 Not Found`.

### Resumen esperado

```json
{
  "accountId": "ACC-001",
  "totalCredits": 5000,
  "totalDebits": 2500,
  "balance": 2500,
  "eventsCount": 4
}
```

Reglas de cálculo:

```text
CREDIT suma al total de créditos.
DEBIT suma al total de débitos.
balance = totalCredits - totalDebits.
```

## 5. Front-end

El frontend es un servicio independiente llamado:

```text
operational-events-frontend
```

URL desplegada:

```text
https://operational-events-frontend-513933962505.us-central1.run.app
```

El navegador consume esta API mediante HTTPS y JSON. El origen permitido se configura en la variable de entorno:

```text
CORS_ALLOWED_ORIGINS
```

La comunicación implementada es:

```text
Frontend Cloud Run
    │
    │ HTTPS + JSON + CORS
    ▼
Backend Cloud Run
```

## 6. Persistencia elegida

Para la prueba técnica se eligió H2 en memoria, una alternativa expresamente permitida por el ejercicio.

Configuración principal:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:eventsdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
  jpa:
    hibernate:
      ddl-auto: create
```

### Motivo de la elección

- Reduce el tiempo de configuración.
- No requiere infraestructura adicional.
- Permite concentrar la evaluación en la API, las reglas de negocio, el frontend y el despliegue.
- Es adecuada para una demostración técnica de corta duración.

### Consideración importante

H2 en memoria no ofrece persistencia durable. Los datos pueden perderse cuando:

- se reinicia la instancia;
- se crea una nueva revisión;
- Cloud Run reemplaza el contenedor;
- se vuelve a desplegar el servicio.

Para reducir inconsistencias durante la demostración se configuró una instancia mínima y una instancia máxima. Esto no convierte H2 en una base persistente.

Para un entorno real se recomienda reemplazar H2 por Cloud SQL, preferentemente PostgreSQL, utilizando Spring Data JPA y variables o secretos para la conexión.

## 7. Diseño y despliegue realizado en GCP

### Servicios utilizados

| Componente | Servicio GCP | Uso |
|---|---|---|
| Back-end | Cloud Run | Ejecución del contenedor Spring Boot. |
| Construcción | Cloud Build | Construcción automática de la imagen desde el `Dockerfile`. |
| Registro de imagen | Artifact Registry | Almacenamiento de la imagen generada. |
| Persistencia demo | H2 dentro del contenedor | Persistencia temporal en memoria. |
| Persistencia recomendada | Cloud SQL | Persistencia durable para ambientes reales. |
| Logs | Cloud Logging | Consulta de logs, errores y solicitudes. |

### Despliegue actual

```text
Servicio: operational-events-api
Región: us-central1
URL: https://operational-events-api-513933962505.us-central1.run.app
Health: https://operational-events-api-513933962505.us-central1.run.app/health
Swagger: https://operational-events-api-513933962505.us-central1.run.app/swagger-ui/index.html
OpenAPI: https://operational-events-api-513933962505.us-central1.run.app/v3/api-docs
```

### 7.1 Preparación de Google Cloud CLI

Verificar y actualizar Google Cloud CLI:

```cmd
gcloud --version
gcloud components update
```

Autenticarse y revisar la cuenta activa:

```cmd
gcloud auth login
gcloud auth list
```

Consultar proyectos disponibles:

```cmd
gcloud projects list
```

### 7.2 Variables utilizadas en CMD

Las siguientes variables fueron utilizadas durante el despliegue:

```cmd
set PROJECT_ID=project-fc5ec977-b23f-4a6a-8f1
set REGION=us-central1
set BACKEND_SERVICE=operational-events-api
set FRONTEND_SERVICE=operational-events-frontend
```

Validación:

```cmd
echo %PROJECT_ID%
echo %REGION%
echo %BACKEND_SERVICE%
echo %FRONTEND_SERVICE%
```

Estas variables existen únicamente durante la sesión actual de CMD.

### 7.3 Configurar proyecto y región

```cmd
gcloud config set project %PROJECT_ID%
gcloud config set run/region %REGION%
gcloud config list
```

### 7.4 Confirmar facturación

```cmd
gcloud billing projects describe %PROJECT_ID%
```

El resultado debe incluir:

```text
billingEnabled: true
```

### 7.5 Habilitar APIs necesarias

```cmd
gcloud services enable ^
  run.googleapis.com ^
  cloudbuild.googleapis.com ^
  artifactregistry.googleapis.com
```

Validar APIs habilitadas:

```cmd
gcloud services list --enabled
```

### 7.6 Entrar al proyecto backend

```cmd
cd /d C:\Proyectos\GCP-BBVA\operational-events-api
```

El comando debe ejecutarse desde la carpeta que contiene:

```text
Dockerfile
pom.xml
src
```

### 7.7 Desplegar el backend

Comando utilizado:

```cmd
gcloud run deploy %BACKEND_SERVICE% ^
  --source . ^
  --project %PROJECT_ID% ^
  --region %REGION% ^
  --allow-unauthenticated ^
  --min 1 ^
  --max 1 ^
  --memory 512Mi ^
  --cpu 1 ^
  --set-env-vars CORS_ALLOWED_ORIGINS=http://localhost:5500,H2_CONSOLE_ENABLED=true
```

Versión en una sola línea:

```cmd
gcloud run deploy %BACKEND_SERVICE% --source . --project %PROJECT_ID% --region %REGION% --allow-unauthenticated --min 1 --max 1 --memory 512Mi --cpu 1 --set-env-vars CORS_ALLOWED_ORIGINS=http://localhost:5500,H2_CONSOLE_ENABLED=false
```

Cloud Run realizó automáticamente lo siguiente:

1. Envió el código fuente a Cloud Build.
2. Construyó la imagen con el `Dockerfile`.
3. Guardó la imagen en Artifact Registry.
4. Creó una revisión de Cloud Run.
5. Enrutó el tráfico a la revisión nueva.
6. Publicó la URL HTTPS del servicio.

> Para un ambiente público real se recomienda desplegar con `H2_CONSOLE_ENABLED=false`.

### 7.8 Obtener la URL del backend

```cmd
gcloud run services describe %BACKEND_SERVICE% --region %REGION% --project %PROJECT_ID% --format="value(status.url)"
```

Guardar la URL para reutilizarla:

```cmd
set BACKEND_URL=https://operational-events-api-513933962505.us-central1.run.app
```

Validar:

```cmd
echo %BACKEND_URL%
```

### 7.9 Actualizar CORS con la URL del frontend

Después de desplegar el frontend se configuró su URL pública como origen permitido:

```cmd
set FRONTEND_URL=https://operational-events-frontend-513933962505.us-central1.run.app
```

```cmd
gcloud run services update %BACKEND_SERVICE% ^
  --project %PROJECT_ID% ^
  --region %REGION% ^
  --update-env-vars CORS_ALLOWED_ORIGINS=%FRONTEND_URL%
```

Versión en una línea:

```cmd
gcloud run services update %BACKEND_SERVICE% --project %PROJECT_ID% --region %REGION% --update-env-vars CORS_ALLOWED_ORIGINS=%FRONTEND_URL%
```

Verificar variables del contenedor:

```cmd
gcloud run services describe %BACKEND_SERVICE% --region %REGION% --project %PROJECT_ID% --format="yaml(spec.template.spec.containers[0].env)"
```

### 7.10 Manejo de variables de entorno

La aplicación utiliza:

| Variable | Uso | Valor de ejemplo |
|---|---|---|
| `PORT` | Puerto entregado automáticamente por Cloud Run. | `8080` |
| `CORS_ALLOWED_ORIGINS` | Orígenes autorizados para consumir la API. | URL del frontend. |
| `H2_CONSOLE_ENABLED` | Habilita o deshabilita la consola H2. | `false` recomendado en nube. |

Cloud Run inyecta `PORT`; no debe establecerse manualmente.

Para datos sensibles de una base real se utilizaría Secret Manager y no variables visibles en texto plano.

### 7.11 Consultar logs

Desde CLI:

```cmd
gcloud run services logs read %BACKEND_SERVICE% ^
  --region %REGION% ^
  --project %PROJECT_ID% ^
  --limit 100
```

Desde Google Cloud Console:

```text
Cloud Run
  → operational-events-api
  → Observabilidad
  → Registros
```

También se puede utilizar Logs Explorer en Cloud Logging para filtrar por severidad, revisión, servicio o texto del mensaje.

### 7.12 Verificar configuración del servicio

```cmd
gcloud run services describe %BACKEND_SERVICE% --region %REGION% --project %PROJECT_ID%
```

Validar principalmente:

```text
URL pública
Puerto 8080
Memoria 512 MiB
CPU 1
Instancias mínimas 1
Instancias máximas 1
Variables de entorno
100 % del tráfico en la revisión activa
```

## 8. Diagrama de arquitectura

Representación simplificada:

```text
Usuario / navegador (Internet)
          │
          │ HTTPS
          ▼
Frontend: operational-events-frontend
Cloud Run + Nginx
          │
          │ HTTPS + JSON + CORS
          ▼
Backend: operational-events-api
Cloud Run + Spring Boot
          │
          ▼
Spring Data JPA + H2 en memoria
```

## 9. Pruebas realizadas

### Pruebas automatizadas

Ejecutar:

```cmd
mvn clean test
```

Las pruebas unitarias cubren, entre otros casos:

- creación de eventos;
- rechazo de `eventId` duplicado;
- cálculo del resumen por cuenta;
- suma de créditos;
- suma de débitos;
- cálculo del balance;
- eliminación individual;
- eliminación total;
- error al eliminar un evento inexistente.

### Pruebas funcionales locales

- Inicio correcto de Spring Boot y Tomcat embebido.
- Registro de eventos mediante Swagger y peticiones HTTP.
- Consulta completa y filtro por `accountId`.
- Resumen de cuenta.
- Manejo de validaciones y errores.
- Health check.

### Pruebas en GCP

Health check:

```cmd
curl https://operational-events-api-513933962505.us-central1.run.app/health
```

Resultado esperado:

```json
{
  "status": "UP"
}
```

También se validó:

- acceso público a Swagger;
- alta y consulta de eventos desde la nube;
- consumo exitoso desde el frontend desplegado;
- CORS entre los dos dominios de Cloud Run;
- actualización de la tabla y del resumen en el frontend;
- eliminación de eventos.

### Evidencia sugerida para la entrega

Se guardan las capturas de las pruebas funcionales dentro del archivo ZIP:

```text
EvidenciasPruebasFuncionales.zip
```

Archivos:

```text
	- 1) GCP-CloudRun_1.png
	- 2) GCP-CloudRun_2.png
	- 3) GCP-CloudRun_3.png
	- 4) BackEnd - Swagger UI.png
	- 5) BackEnd - OpenAPI.png
	- 6) Pantalla FrontEnd_1.png
	- 7) Pantalla FrontEnd_2.png
	- 8) Pantalla FrontEnd_3.png
	- 9) Pantalla FrontEnd Validaciones Basicas.png
	- 10) Flujo FrontEnd_1.png
	- 11) Flujo FrontEnd_2.png
	- 12) Flujo FrontEnd_3.png
	- 13) Flujo FrontEnd_4.png
	- 14) Flujo FrontEnd_5.png
	- 15) Flujo FrontEnd_6.png
	- 16) Flujo FrontEnd_7.png
	- 17) Flujo FrontEnd_8.png
	- 18) Flujo FrontEnd_9.png
	- 19) Flujo FrontEnd_10.png
	- 20) Flujo FrontEnd_11.png
	- 21) Flujo FrontEnd_12.png
	- 22) Flujo FrontEnd_13.png
	- 23) Flujo FrontEnd_14.png
	- 24) Flujo FrontEnd_15.png
	- 25) Flujo FrontEnd_16.png
	- 26) Flujo FrontEnd_17.png
	- 27) Flujo FrontEnd_18.png
```

## 10. Limitaciones

- H2 almacena los datos en memoria y no garantiza persistencia después de reinicios o nuevas revisiones.
- La solución no implementa autenticación ni autorización.
- La API se expone públicamente para facilitar la demostración.
- No existe paginación para listas grandes de eventos.
- No se implementó rate limiting.
- No se utiliza una base distribuida ni un mecanismo de caché.
- El servicio está limitado a una instancia para reducir inconsistencias durante la demo con H2.
- La consola H2 no debería permanecer habilitada en un entorno público.

## 11. Mejoras futuras

### Persistencia real

- Migrar H2 a Cloud SQL con PostgreSQL.
- Utilizar Cloud SQL Connector o conexión privada.
- Administrar credenciales mediante Secret Manager.

### Mayor tráfico y disponibilidad

Para soportar más tráfico se realizarían los siguientes cambios:

1. Sustituir H2 por Cloud SQL o Firestore.
2. Eliminar la restricción de una sola instancia.
3. Configurar múltiples instancias máximas según carga.
4. Ajustar la concurrencia de Cloud Run.
5. Configurar un pool de conexiones adecuado, por ejemplo HikariCP.
6. Agregar paginación a `GET /events`.
7. Incorporar índices sobre `eventId`, `accountId` y `eventTime`.
8. Agregar caché con Memorystore cuando el patrón de lectura lo justifique.
9. Implementar pruebas de carga y monitoreo con Cloud Monitoring.
10. Configurar alertas por latencia, tasa de errores y uso de recursos.

### Seguridad y operación

- Proteger la API con IAM, OAuth 2.0 o JWT.
- Deshabilitar la consola H2 en nube.
- Implementar logging estructurado.
- Agregar trazabilidad y correlación de solicitudes.
- Configurar CI/CD desde un repositorio Git.
- Agregar análisis de calidad y seguridad de dependencias.

## 12. Uso de IA o herramientas externas

Se utilizó inteligencia artificial como herramienta de apoyo para:

- revisar el entendimiento del enunciado;
- proponer la estructura inicial del proyecto;
- revisar validaciones y casos de error;
- explicar configuraciones de Spring Boot, Docker y Cloud Run;
- preparar y depurar comandos `gcloud`;
- estructurar la documentación del README;
- identificar limitaciones y alternativas de mejora.

Todo el código, las configuraciones y los comandos fueron revisados, ejecutados y validados manualmente. La decisión final sobre arquitectura, persistencia y despliegue fue tomada considerando el alcance y el tiempo de la prueba técnica.

Herramientas externas utilizadas:

- IntelliJ IDEA o IDE equivalente.
- Maven.
- Swagger UI.
- Google Cloud CLI.
- Google Cloud Console.
- Docker.
- Node.js y `http-server` para ejecutar el frontend local.
