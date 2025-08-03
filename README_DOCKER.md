# 🐳 Docker Deployment Guide

Este documento explica cómo desplegar la aplicación **banking** usando Docker.

## 📋 Prerrequisitos

- Docker Desktop instalado
- Docker Compose instalado
- Al menos 2GB de RAM disponible

## 🚀 Despliegue Rápido

### 1. Construir y ejecutar con Docker Compose

```bash
# Construir y levantar todos los servicios
docker-compose up --build

# Ejecutar en segundo plano
docker-compose up -d --build
```

### 2. Verificar el estado de los servicios

```bash
# Ver logs de todos los servicios
docker-compose logs -f

# Ver logs de un servicio específico
docker-compose logs -f app
docker-compose logs -f mysql

# Verificar estado de los contenedores
docker-compose ps
```

### 3. Acceder a la aplicación

- **API REST**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

## 🛠️ Comandos Útiles

### Gestión de contenedores

```bash
# Detener todos los servicios
docker-compose down

# Detener y eliminar volúmenes (⚠️ Esto eliminará la base de datos)
docker-compose down -v

# Reiniciar servicios
docker-compose restart

# Reconstruir solo la aplicación
docker-compose up --build app
```

### Acceso a contenedores

```bash
# Acceder al contenedor de la aplicación
docker-compose exec app sh

# Acceder a MySQL
docker-compose exec mysql mysql -u root -p

# Ver logs en tiempo real
docker-compose logs -f app
```

### Limpieza

```bash
# Eliminar contenedores, redes y volúmenes
docker-compose down -v --remove-orphans

# Eliminar imágenes no utilizadas
docker image prune -f

# Limpieza completa de Docker
docker system prune -a
```

## 📊 Monitoreo

### Health Checks

Los servicios incluyen health checks automáticos:

- **MySQL**: Verifica que la base de datos esté respondiendo
- **App**: Verifica que la aplicación esté disponible en el puerto 8080

### Logs

```bash
# Ver logs de la aplicación
docker-compose logs app

# Ver logs de MySQL
docker-compose logs mysql

# Seguir logs en tiempo real
docker-compose logs -f
```

## 🔧 Configuración

### Variables de Entorno

Las variables de entorno se pueden modificar en `docker-compose.yml`:

```yaml
environment:
  SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/banking
  SPRING_DATASOURCE_USERNAME: root
  SPRING_DATASOURCE_PASSWORD: Illidaris1212.
  SPRING_JPA_HIBERNATE_DDL_AUTO: update
```

### Puertos

- **Aplicación**: 8080
- **MySQL**: 3306

### Volúmenes

- **MySQL Data**: `mysql_data` (persistente)

## 🗄️ Base de Datos

### Conexión a MySQL

```bash
# Conectar desde el host
mysql -h localhost -P 3306 -u root -p

# Conectar desde dentro del contenedor
docker-compose exec mysql mysql -u root -p
```

### Credenciales

- **Usuario**: root
- **Contraseña**: Illidaris1212.
- **Base de datos**: banking

## 🐛 Troubleshooting

### Problemas Comunes

1. **Puerto 8080 ocupado**
   ```bash
   # Cambiar puerto en docker-compose.yml
   ports:
     - "8081:8080"  # Usar puerto 8081 en lugar de 8080
   ```

2. **Puerto 3306 ocupado**
   ```bash
   # Cambiar puerto en docker-compose.yml
   ports:
     - "3307:3306"  # Usar puerto 3307 en lugar de 3306
   ```

3. **Error de conexión a la base de datos**
   ```bash
   # Verificar que MySQL esté ejecutándose
   docker-compose ps mysql
   
   # Ver logs de MySQL
   docker-compose logs mysql
   ```

4. **Aplicación no inicia**
   ```bash
   # Ver logs de la aplicación
   docker-compose logs app
   
   # Verificar health check
   curl http://localhost:8080/actuator/health
   ```

### Logs Detallados

```bash
# Ver logs con timestamps
docker-compose logs -t

# Ver logs de los últimos 100 líneas
docker-compose logs --tail=100

# Ver logs de un servicio específico con timestamps
docker-compose logs -t app
```

## 📝 Estructura del Proyecto

```
banking/
├── Dockerfile                 # Configuración de la imagen de la aplicación
├── docker-compose.yml         # Orquestación de servicios
├── .dockerignore             # Archivos a ignorar en el build
├── docker/
│   └── mysql/
│       └── init/
│           └── 01-init.sql   # Script de inicialización de MySQL
└── src/main/resources/
    └── application-docker.properties  # Configuración específica para Docker
```

## 🔒 Seguridad

### Recomendaciones

1. **Cambiar contraseñas por defecto** en producción
2. **Usar variables de entorno** para credenciales sensibles
3. **Limitar acceso a puertos** según sea necesario
4. **Usar redes Docker** para aislar servicios

### Variables de Entorno para Producción

```bash
# Crear archivo .env
SPRING_DATASOURCE_PASSWORD=tu_contraseña_segura
MYSQL_ROOT_PASSWORD=tu_contraseña_segura
```

## 🚀 Despliegue en Producción

### Consideraciones

1. **Usar un registry de imágenes** (Docker Hub, AWS ECR, etc.)
2. **Configurar backups** de la base de datos
3. **Implementar logging centralizado**
4. **Configurar monitoreo** (Prometheus, Grafana, etc.)
5. **Usar un reverse proxy** (Nginx, Traefik, etc.)

### Ejemplo de docker-compose.prod.yml

```yaml
version: '3.8'
services:
  app:
    image: tu-registry/banking:latest
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    restart: always
    # ... más configuración para producción
``` 