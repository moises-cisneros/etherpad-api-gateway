# Etherpad API Gateway - Java & Python Clients

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Python](https://img.shields.io/badge/Python-3.8%2B-blue.svg)](https://www.python.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.104.1-green.svg)](https://fastapi.tiangolo.com/)
[![Docker](https://img.shields.io/badge/Docker-24.0.7-blue.svg)](https://www.docker.com/)

> **Gateway API para Etherpad** que expone servicios REST para gestionar pads colaborativos. Incluye clientes en **Java (Spring Boot)** y **Python (FastAPI)**, más un entorno completo con Docker Compose.

## 🚀 Características

- ✅ **Cliente Java** con Spring Boot (listo para producción)
- ✅ **Cliente Python** con FastAPI (para pruebas rápidas y desarrollo)
- ✅ **Servidor Etherpad** + PostgreSQL via Docker Compose
- ✅ API REST completa (crear, leer, actualizar, eliminar pads)
- ✅ Soporte para CORS y manejo de errores
- ✅ Fácil de integrar en cualquier backend
- ✅ **Script automático** para generar API key (`generate.sh`)

## 📦 Tecnologías

| Componente           | Tecnología                                |
|----------------------|-------------------------------------------|
| **Java Client**      | Spring Boot 3.1.5, Maven, java-etherpad-lite |
| **Python Client**    | FastAPI, Uvicorn, pyetherpadlite          |
| **Etherpad Server**  | Etherpad 3.2.0 (Docker)                  |
| **Base de datos**    | PostgreSQL 15                             |
| **Containerización** | Docker Compose                            |

## 📁 Estructura del proyecto

```
.
├── docker-compose.yml          # Entorno completo (Etherpad + PostgreSQL)
├── etherpad-java-client/       # Cliente Java (Spring Boot)
│   ├── src/                     # Código fuente
│   ├── pom.xml                  # Dependencias Maven
│   └── HELP.md                  # Ayuda de Spring Boot
├── etherpad-python-client/      # Cliente Python (FastAPI)
│   ├── main.py                  # Aplicación Python
│   └── requirements.txt         # Dependencias pip
├── generate.sh                  # Script para generar API key
├── request.http                 # Ejemplos de peticiones (REST Client)
├── .gitignore
├── LICENSE
└── README.md
```

## 🛠️ Requisitos previos

- **Docker** y **Docker Compose** (para el servidor Etherpad)
- **Java 17** (para el cliente Spring Boot)
- **Maven** (opcional, puedes usar el wrapper `./mvnw`)
- **Python 3.8+** (para el cliente Python)

## 🐳 Configuración de Docker Compose

El archivo `docker-compose.yml` incluye:

- **Etherpad**: expuesto en el puerto 9001, con `AUTHENTICATION_METHOD=apikey`
- **PostgreSQL**: base de datos persistente para los pads
- Volúmenes para datos y plugins

### Variables de entorno

Crea un archivo `.env` para personalizar o renombra el `.env.example`:

```bash
# .env
DOCKER_COMPOSE_POSTGRES_PASSWORD=you_password
DOCKER_COMPOSE_POSTGRES_USER=you_user
DOCKER_COMPOSE_POSTGRES_DATABASE=etherpad
DOCKER_COMPOSE_APP_ADMIN_PASSWORD=you_admin_password
DOCKER_COMPOSE_APP_PORT_PUBLISHED=9001
```

## 🔧 Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/moises-cisneros/etherpad-api-gateway.git
cd etherpad-api-gateway
```

### 2. Generar API key

```bash
chmod +x generate.sh
./generate.sh
```

Esto creará un archivo `apikey.txt` con una API key aleatoria.

### 3. Levantar el servidor Etherpad

```bash
docker-compose up -d
```

Esto iniciará Etherpad en `http://localhost:9001` con PostgreSQL como base de datos.

### 4. Ejecutar el cliente Java (Spring Boot)

```bash
cd etherpad-java-client
./mvnw spring-boot:run
```

El servidor REST estará disponible en `http://localhost:8080`

### 5. Ejecutar el cliente Python (FastAPI)

```bash
cd etherpad-python-client
pip install -r requirements.txt
python main.py
```

El servidor REST estará disponible en `http://localhost:8000`

## 🌐 Endpoints del cliente Java (Spring Boot)

| Método | Endpoint                                      | Descripción                          |
|--------|-----------------------------------------------|--------------------------------------|
| GET    | `/api/etherpad/health`                        | Estado del servicio                  |
| GET    | `/api/etherpad/pads`                          | Listar todos los pads                |
| POST   | `/api/etherpad/pads`                          | Crear un nuevo pad                   |
| GET    | `/api/etherpad/pads/{padId}/content`          | Obtener contenido de un pad          |
| PUT    | `/api/etherpad/pads/{padId}/content`          | Reemplazar contenido de un pad       |
| DELETE | `/api/etherpad/pads/{padId}`                  | Eliminar un pad                      |
| GET    | `/api/etherpad/pads/{padId}/revisions`        | Número de revisiones                 |
| GET    | `/api/etherpad/pads/{padId}/readonly`         | URL de solo lectura                  |

### Ejemplos Java con `curl`

```bash
# Health check
curl http://localhost:8080/api/etherpad/health

# Crear un pad
curl -X POST http://localhost:8080/api/etherpad/pads \
  -H "Content-Type: application/json" \
  -d '{"pad_id":"demo-java","text":"Hola desde Spring Boot"}'

# Obtener contenido
curl http://localhost:8080/api/etherpad/pads/demo-java/content

# Actualizar contenido
curl -X PUT http://localhost:8080/api/etherpad/pads/demo-java/content \
  -H "Content-Type: application/json" \
  -d '{"text":"Texto actualizado desde Java"}'

# Listar todos los pads
curl http://localhost:8080/api/etherpad/pads

# Ver revisiones
curl http://localhost:8080/api/etherpad/pads/demo-java/revisions

# Obtener URL de solo lectura
curl http://localhost:8080/api/etherpad/pads/demo-java/readonly

# Eliminar un pad
curl -X DELETE http://localhost:8080/api/etherpad/pads/demo-java
```

## 🐍 Endpoints del cliente Python (FastAPI)

| Método | Endpoint                    | Descripción                          |
|--------|-----------------------------|--------------------------------------|
| GET    | `/`                         | Estado del servicio                  |
| GET    | `/pads`                     | Listar todos los pads                |
| POST   | `/pads/create`              | Crear un nuevo pad                   |
| GET    | `/pads/{padId}/content`     | Obtener contenido de un pad          |
| POST   | `/pads/{padId}/content`     | Reemplazar contenido de un pad       |
| DELETE | `/pads/{padId}`             | Eliminar un pad                      |
| GET    | `/pads/{padId}/revisions`   | Número de revisiones                 |
| GET    | `/pads/{padId}/readonly`    | URL de solo lectura                  |

### Ejemplos Python con `curl`

```bash
# Health check
curl http://localhost:8000/

# Crear un pad
curl -X POST http://localhost:8000/pads/create \
  -H "Content-Type: application/json" \
  -d '{"pad_id":"demo-python","text":"Hola desde FastAPI"}'

# Obtener contenido
curl http://localhost:8000/pads/demo-python/content

# Actualizar contenido
curl -X POST http://localhost:8000/pads/demo-python/content \
  -H "Content-Type: application/json" \
  -d '{"pad_id":"demo-python","text":"Texto actualizado desde Python"}'

# Listar todos los pads
curl http://localhost:8000/pads

# Ver revisiones
curl http://localhost:8000/pads/demo-python/revisions

# Obtener URL de solo lectura
curl http://localhost:8000/pads/demo-python/readonly

# Eliminar un pad
curl -X DELETE http://localhost:8000/pads/demo-python
```

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más detalles.

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor, abre un issue o envía un pull request.

## 📧 Contacto

Creado por [Moises Cisneros](mailto:moisescisnerosdl@gmail.com) – si te gusta el proyecto, ¡dale una estrella ⭐!

---
Hecho con ❤️ y mucha colaboración real.
