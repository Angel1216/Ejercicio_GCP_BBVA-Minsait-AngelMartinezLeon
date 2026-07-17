# Prueba técnica GCP Fullstack - Front-end

## 1. Descripción

`operational-events-frontend` es la interfaz web de la solución de eventos operativos. Fue construida con HTML, CSS y JavaScript simple, una de las alternativas permitidas por el ejercicio.

La pantalla permite:

- registrar eventos;
- consultar todos los eventos;
- filtrar eventos por cuenta;
- consultar el resumen financiero de una cuenta;
- eliminar un evento;
- eliminar todos los eventos;
- visualizar el estado del backend;
- mostrar estados de carga, validaciones y errores.

El frontend fue empaquetado en un contenedor Nginx y desplegado como un servicio independiente en Google Cloud Run. El navegador consume por HTTPS el backend desplegado en otro servicio de Cloud Run.

### Implementación realizada

```text
Usuario / navegador
       │
       │ HTTPS
       ▼
Frontend Cloud Run + Nginx
       │
       │ fetch + HTTPS + JSON + CORS
       ▼
Backend Cloud Run + Spring Boot
```

## 2. Tecnologías usadas

- HTML5.
- CSS3.
- JavaScript ES6+.
- Fetch API.
- Node.js para herramientas locales.
- `http-server` para ejecución local.
- Nginx 1.27 Alpine para el contenedor.
- Docker.
- Google Cloud Run.
- Google Cloud Build.
- Google Artifact Registry.
- Google Cloud Logging.

No se utilizó un framework frontend porque el alcance requería una pantalla simple y el enunciado permite HTML/JavaScript.

## 3. Cómo ejecutar localmente

### Requisitos

- Node.js LTS.
- npm, incluido con Node.js.
- Backend ejecutándose en `http://localhost:8080`.

Verificar instalaciones:

```cmd
node -v
npm -v
```

### Instalar `http-server`

La instalación global se realiza una sola vez:

```cmd
npm install -g http-server
```

### Configurar la URL local del backend

El archivo `runtime-config.js` debe contener:

```javascript
window.RUNTIME_CONFIG = {
    API_BASE_URL: "http://localhost:8080",
    REQUEST_TIMEOUT_MS: 10000
};
```

### Levantar el frontend

Desde la carpeta raíz del proyecto:

```cmd
cd /d C:\Proyectos\GCP-BBVA\operational-events-frontend
http-server -p 5500
```

Abrir en el navegador:

```text
http://localhost:5500
```

No se recomienda abrir `index.html` directamente con `file://`, porque el navegador puede aplicar restricciones diferentes para solicitudes HTTP y CORS.

### Backend local requerido

El backend debe estar disponible en:

```text
http://localhost:8080
```

Y debe permitir el origen:

```text
http://localhost:5500
```

Configuración esperada en el backend:

```text
CORS_ALLOWED_ORIGINS=http://localhost:5500
```

## 4. Endpoints consumidos

| Método | Endpoint | Uso en la interfaz |
|---|---|---|
| `POST` | `/events` | Registrar un evento. |
| `GET` | `/events` | Cargar la tabla completa. |
| `GET` | `/events?accountId=ACC-001` | Filtrar por cuenta. |
| `GET` | `/accounts/{accountId}/summary` | Consultar el resumen financiero. |
| `GET` | `/health` | Mostrar disponibilidad de la API. |
| `DELETE` | `/events/{eventId}` | Eliminar un evento. |
| `DELETE` | `/events` | Eliminar todos los eventos. |

La URL base no está escrita directamente dentro de `app.js`. Se obtiene desde la configuración en tiempo de ejecución.

## 5. Front-end

### Funcionalidades

- Formulario de registro.
- Validación mínima de campos obligatorios.
- Validación de monto mayor a cero.
- Selectores para `DEBIT`, `CREDIT`, `WEB`, `APP` y `BRANCH`.
- Conversión de fecha a formato ISO-8601.
- Tabla de eventos.
- Filtro por `accountId`.
- Consulta de resumen.
- Estado visual del backend.
- Loading durante solicitudes.
- Manejo de errores HTTP y de red.
- Mensajes de confirmación.
- Confirmación antes de eliminaciones.

### Configuración del cliente HTTP

`js/config.js` transforma la configuración en tiempo de ejecución en una configuración inmutable:

```javascript
windowObject.APP_CONFIG = Object.freeze({
    apiBaseUrl: String(runtimeConfig.API_BASE_URL || "http://localhost:8080").replace(/\/$/, ""),
    requestTimeoutMs: Number(runtimeConfig.REQUEST_TIMEOUT_MS || 10000)
});
```

`js/app.js` utiliza esta URL para construir las peticiones reales al backend.

### Ejecución en contenedor

El contenedor utiliza Nginx y escucha en el puerto `8080`, compatible con Cloud Run.

El archivo `docker-entrypoint.sh` genera `runtime-config.js` al iniciar el contenedor:

```javascript
window.RUNTIME_CONFIG = {
    API_BASE_URL: "URL_DEL_BACKEND",
    REQUEST_TIMEOUT_MS: 10000
};
```

Por esta razón no es necesario reconstruir la imagen para cambiar la URL del backend; basta con actualizar la variable de entorno del servicio.

## 6. Persistencia elegida

El frontend no persiste información directamente.

Toda la información es enviada y consultada mediante la API REST:

```text
Frontend
   │
   │ HTTPS + JSON
   ▼
Backend
   │
   ▼
H2 en memoria
```

Para la demostración, el backend utiliza H2 en memoria. Esta alternativa fue elegida por simplicidad y tiempo, y está permitida por el ejercicio.

En un ambiente real se recomienda que el backend utilice Cloud SQL con PostgreSQL. Este cambio no requeriría modificar la interfaz mientras se mantenga el mismo contrato REST.

## 7. Diseño y despliegue realizado en GCP

### Servicios utilizados

| Componente | Servicio GCP | Uso |
|---|---|---|
| Front-end | Cloud Run | Ejecución del contenedor Nginx. |
| Construcción | Cloud Build | Construcción automática desde el `Dockerfile`. |
| Registro de imagen | Artifact Registry | Almacenamiento de la imagen. |
| Back-end consumido | Cloud Run | API REST independiente. |
| Logs | Cloud Logging | Logs de Nginx y solicitudes del servicio. |

### Despliegue actual

```text
Servicio: operational-events-frontend
Región: us-central1
URL: https://operational-events-frontend-513933962505.us-central1.run.app
```

Backend configurado:

```text
https://operational-events-api-513933962505.us-central1.run.app
```

### 7.1 Preparación de Google Cloud CLI

Verificar y actualizar Google Cloud CLI:

```cmd
gcloud --version
gcloud components update
```

Autenticarse:

```cmd
gcloud auth login
gcloud auth list
```

Consultar proyectos:

```cmd
gcloud projects list
```

### 7.2 Variables utilizadas en CMD

```cmd
set PROJECT_ID=project-fc5ec977-b23f-4a6a-8f1
set REGION=us-central1
set BACKEND_SERVICE=operational-events-api
set FRONTEND_SERVICE=operational-events-frontend
set BACKEND_URL=https://operational-events-api-513933962505.us-central1.run.app
```

Validar:

```cmd
echo %PROJECT_ID%
echo %REGION%
echo %BACKEND_SERVICE%
echo %FRONTEND_SERVICE%
echo %BACKEND_URL%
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

Validar:

```cmd
gcloud services list --enabled
```

### 7.6 Entrar al proyecto frontend

```cmd
cd /d C:\Proyectos\GCP-BBVA\operational-events-frontend
```

El despliegue debe ejecutarse desde la carpeta que contiene:

```text
Dockerfile
docker-entrypoint.sh
nginx.conf
index.html
runtime-config.js
css
js
```

### 7.7 Desplegar el frontend

Comando utilizado:

```cmd
gcloud run deploy %FRONTEND_SERVICE% ^
  --source . ^
  --project %PROJECT_ID% ^
  --region %REGION% ^
  --allow-unauthenticated ^
  --min 0 ^
  --max 1 ^
  --memory 256Mi ^
  --cpu 1 ^
  --set-env-vars API_BASE_URL=%BACKEND_URL%,REQUEST_TIMEOUT_MS=10000
```

Versión en una sola línea con la URL real:

```cmd
gcloud run deploy %FRONTEND_SERVICE% --source . --project %PROJECT_ID% --region %REGION% --allow-unauthenticated --min 0 --max 1 --memory 256Mi --cpu 1 --set-env-vars API_BASE_URL=https://operational-events-api-513933962505.us-central1.run.app,REQUEST_TIMEOUT_MS=10000
```

Cloud Run realizó automáticamente:

1. Carga del código fuente.
2. Construcción de la imagen con Cloud Build.
3. Almacenamiento de la imagen en Artifact Registry.
4. Creación de una revisión.
5. Asignación de una URL HTTPS.
6. Enrutamiento del tráfico a la revisión activa.

### 7.8 Obtener la URL del frontend

```cmd
gcloud run services describe %FRONTEND_SERVICE% --region %REGION% --project %PROJECT_ID% --format="value(status.url)"
```

Guardar la URL:

```cmd
set FRONTEND_URL=https://operational-events-frontend-513933962505.us-central1.run.app
```

Validar:

```cmd
echo %FRONTEND_URL%
```

### 7.9 Configurar CORS en el backend

Como las solicitudes son realizadas por el navegador, el backend debe permitir exactamente el origen público del frontend:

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

Verificar la variable:

```cmd
gcloud run services describe %BACKEND_SERVICE% --region %REGION% --project %PROJECT_ID% --format="yaml(spec.template.spec.containers[0].env)"
```

### 7.10 Manejo de variables de entorno

| Variable | Uso | Valor desplegado |
|---|---|---|
| `API_BASE_URL` | URL base del backend. | `https://operational-events-api-513933962505.us-central1.run.app` |
| `REQUEST_TIMEOUT_MS` | Tiempo máximo por solicitud. | `10000` |
| `PORT` | Puerto proporcionado por Cloud Run. | `8080` |

Cloud Run inyecta `PORT` automáticamente. Nginx está configurado para escuchar en el puerto `8080`.

Las variables `API_BASE_URL` y `REQUEST_TIMEOUT_MS` son leídas por `docker-entrypoint.sh`, que genera `runtime-config.js` al iniciar el contenedor.

Verificar la configuración publicada:

```cmd
curl https://operational-events-frontend-513933962505.us-central1.run.app/runtime-config.js
```

Resultado esperado:

```javascript
window.RUNTIME_CONFIG = {
    API_BASE_URL: "https://operational-events-api-513933962505.us-central1.run.app",
    REQUEST_TIMEOUT_MS: 10000
};
```

### 7.11 Consultar logs

Desde CLI:

```cmd
gcloud run services logs read %FRONTEND_SERVICE% ^
  --region %REGION% ^
  --project %PROJECT_ID% ^
  --limit 100
```

Desde Google Cloud Console:

```text
Cloud Run
  → operational-events-frontend
  → Observabilidad
  → Registros
```

Los errores de JavaScript y CORS se revisan adicionalmente en las herramientas de desarrollo del navegador:

```text
F12
  → Console
  → Network
```

### 7.12 Verificar configuración del servicio

```cmd
gcloud run services describe %FRONTEND_SERVICE% --region %REGION% --project %PROJECT_ID%
```

Validar:

```text
URL pública
Puerto 8080
Memoria 256 MiB
CPU 1
Instancias mínimas 0
Instancias máximas 1
API_BASE_URL
REQUEST_TIMEOUT_MS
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

### Pruebas locales

- Carga correcta desde `http://localhost:5500`.
- Comunicación con el backend local en `http://localhost:8080`.
- Registro de eventos.
- Validaciones del formulario.
- Carga de la tabla.
- Filtro por cuenta.
- Consulta de resumen.
- Manejo de cuenta inexistente.
- Eliminación individual.
- Eliminación total.
- Indicadores de loading.
- Mensajes de error y confirmación.

### Pruebas en GCP

- Acceso público al frontend en Cloud Run.
- Carga correcta de HTML, CSS y JavaScript desde Nginx.
- Generación correcta de `runtime-config.js`.
- Consumo del backend desplegado mediante HTTPS.
- CORS configurado con el dominio real del frontend.
- Alta y consulta de eventos desde la nube.
- Actualización del resumen.
- Eliminación de eventos.
- Indicador de API disponible.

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

- No se utilizó un framework frontend; la aplicación es deliberadamente simple.
- No se implementó autenticación ni autorización.
- La URL del servicio es pública para facilitar la demostración.
- El estado depende de la persistencia temporal del backend con H2.
- No existen paginación ni virtualización para tablas muy grandes.
- No se agregó un pipeline automatizado de pruebas frontend.
- Los errores del navegador no se envían a una plataforma central de observabilidad.
- El frontend puede presentar un arranque en frío porque su mínimo de instancias es cero.

## 11. Mejoras futuras

### Para soportar más tráfico

1. Aumentar el máximo de instancias de Cloud Run.
2. Mantener el frontend sin estado para permitir escalamiento horizontal.
3. Utilizar Cloud CDN delante de contenido estático cuando el volumen lo justifique.
4. Evaluar Firebase Hosting o Cloud Storage + Cloud CDN para contenido completamente estático.
5. Configurar políticas de caché para CSS, JavaScript e imágenes.
6. Minificar y versionar recursos estáticos.
7. Agregar compresión y cabeceras de seguridad en Nginx.
8. Incorporar pruebas de rendimiento y monitoreo.

### Funcionales y de calidad

- Agregar paginación y ordenamiento en la tabla.
- Agregar búsqueda avanzada.
- Implementar pruebas unitarias de JavaScript.
- Implementar pruebas end-to-end.
- Mejorar accesibilidad y navegación por teclado.
- Incorporar un framework como Vue si la interfaz crece.
- Agregar autenticación con Identity Platform, OAuth 2.0 o una solución corporativa.
- Configurar CI/CD desde GitHub, GitLab o Cloud Build.
- Centralizar errores frontend en una herramienta de observabilidad.

### Persistencia

Migrar el backend de H2 a Cloud SQL con PostgreSQL. El frontend seguiría consumiendo los mismos endpoints, por lo que el cambio podría ser transparente para la interfaz.

## 12. Uso de IA o herramientas externas

Se utilizó inteligencia artificial como apoyo para:

- revisar el alcance funcional del frontend;
- proponer una estructura simple sin framework;
- revisar el consumo de la API con Fetch;
- revisar manejo de loading, validaciones y errores;
- preparar el contenedor Nginx;
- configurar variables en tiempo de ejecución;
- preparar y depurar comandos de Cloud Run;
- estructurar la documentación del README.

Todo el código y las configuraciones fueron revisados y probados manualmente, tanto en local como en Google Cloud. La comunicación real entre el frontend y el backend fue validada desde el navegador.

Herramientas externas utilizadas:

- Visual Studio Code o IDE equivalente.
- Node.js.
- npm.
- `http-server`.
- Docker.
- Google Cloud CLI.
- Google Cloud Console.
- Herramientas de desarrollo del navegador.
