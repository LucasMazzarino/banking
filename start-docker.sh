#!/bin/bash

# Script de inicio rápido para Docker
# Autor: Sistema de Banking
# Fecha: $(date)

echo "🐳 Iniciando Banking con Docker..."
echo "=========================================="

# Verificar si Docker está ejecutándose
if ! docker info > /dev/null 2>&1; then
    echo "❌ Error: Docker no está ejecutándose"
    echo "Por favor, inicia Docker Desktop y vuelve a intentar"
    exit 1
fi

# Verificar si docker-compose está disponible
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Error: docker-compose no está instalado"
    echo "Por favor, instala docker-compose y vuelve a intentar"
    exit 1
fi

echo "✅ Docker y docker-compose están disponibles"

# Detener contenedores existentes si los hay
echo "🛑 Deteniendo contenedores existentes..."
docker-compose down

# Construir y levantar servicios
echo "🔨 Construyendo y levantando servicios..."
docker-compose up --build -d

# Esperar a que los servicios estén listos
echo "⏳ Esperando a que los servicios estén listos..."
sleep 30

# Verificar estado de los servicios
echo "📊 Verificando estado de los servicios..."
docker-compose ps

# Verificar health checks
echo "🏥 Verificando health checks..."

# Verificar MySQL
if docker-compose exec mysql mysqladmin ping -h localhost --silent; then
    echo "✅ MySQL está funcionando correctamente"
else
    echo "❌ MySQL no está respondiendo"
fi

# Verificar aplicación
if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "✅ Aplicación está funcionando correctamente"
else
    echo "❌ Aplicación no está respondiendo"
fi

echo ""
echo "🎉 ¡Despliegue completado!"
echo ""
echo "📱 URLs de acceso:"
echo "   • API REST: http://localhost:8080"
echo "   • Swagger UI: http://localhost:8080/swagger-ui.html"
echo "   • Health Check: http://localhost:8080/actuator/health"
echo ""
echo "🗄️ Base de datos:"
echo "   • Host: localhost"
echo "   • Puerto: 3306"
echo "   • Usuario: root"
echo "   • Contraseña: Illidaris1212."
echo "   • Base de datos: banking"
echo ""
echo "📋 Comandos útiles:"
echo "   • Ver logs: docker-compose logs -f"
echo "   • Detener: docker-compose down"
echo "   • Reiniciar: docker-compose restart"
echo "" 