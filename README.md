# ParqueSoft Ecommerce API

Backend de e-commerce construido con Java y Spring Boot. Incluye autenticacion, productos, categorias, clientes y pedidos.

## Requisitos

- JDK 25 o compatible con el `pom.xml`
- PostgreSQL

## Configuracion

Copia `.env.example` como referencia y define estas variables en tu entorno antes de iniciar la aplicacion:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET` (usa un valor aleatorio largo y privado)
- `CORS_ALLOWED_ORIGINS`

No guardes valores reales de contrasenas ni claves en Git.

## Ejecutar en Windows

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/ecommerce"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "tu-contrasena-local"
$env:JWT_SECRET = "tu-clave-aleatoria-larga"
.\mvnw.cmd spring-boot:run
```

La API usa el puerto `8081` por defecto. La documentacion OpenAPI queda disponible en `/v3/api-docs` cuando la aplicacion esta en marcha.
