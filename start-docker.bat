@echo off
REM Script de inicio rápido para Docker (Windows)
REM Autor: Sistema de Banking
REM Fecha: %date%

echo 🐳 Iniciando Banking con Docker...
echo ==========================================

REM Verificar si Docker está ejecutándose
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Error: Docker no está ejecutándose
    echo Por favor, inicia Docker Desktop y vuelve a intentar
    pause
    exit /b 1
)

REM Verificar si docker-compose está disponible
docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Error: docker-compose no está instalado
    echo Por favor, instala docker-compose y vuelve a intentar
    pause
    exit /b 1
)

echo ✅ Docker y docker-compose están disponibles

REM Detener contenedores existentes si los hay
echo 🛑 Deteniendo contenedores existentes...
docker-compose down

REM Construir y levantar servicios
echo 🔨 Construyendo y levantando servicios...
docker-compose up --build -d

REM Esperar a que los servicios estén listos
echo ⏳ Esperando a que los servicios estén listos...
timeout /t 30 /nobreak >nul

REM Verificar estado de los servicios
echo 📊 Verificando estado de los servicios...
docker-compose ps

REM Verificar health checks
echo 🏥 Verificando health checks...

REM Verificar MySQL
docker-compose exec mysql mysqladmin ping -h localhost --silent
if %errorlevel% equ 0 (
    echo ✅ MySQL está funcionando correctamente
) else (
    echo ❌ MySQL no está respondiendo
)

REM Verificar aplicación
curl -f http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Aplicación está funcionando correctamente
) else (
    echo ❌ Aplicación no está respondiendo
)

echo.
echo 🎉 ¡Despliegue completado!
echo.
echo 📱 URLs de acceso:
echo    • API REST: http://localhost:8080
echo    • Swagger UI: http://localhost:8080/swagger-ui.html
echo    • Health Check: http://localhost:8080/actuator/health
echo.
echo 🗄️ Base de datos:
echo    • Host: localhost
echo    • Puerto: 3306
echo    • Usuario: root
echo    • Contraseña: Illidaris1212.
echo    • Base de datos: banking
echo.
echo 📋 Comandos útiles:
echo    • Ver logs: docker-compose logs -f
echo    • Detener: docker-compose down
echo    • Reiniciar: docker-compose restart
echo.
pause 