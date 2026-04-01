# PanSoft POS

Sistema de cajero para panaderia construido con Spring Boot, Thymeleaf y PostgreSQL, preparado para publicarse en internet como una aplicacion web real.

## Que incluye esta primera version

- Dashboard con metricas de ventas del dia
- Modulo de caja para registrar ventas
- Catalogo de productos con formulario de creacion
- Control simple de inventario al vender
- Base de datos H2 con datos de ejemplo
- Login con roles `ADMIN`, `CAJERO` y `SUPERVISOR`
- Apertura y cierre de caja por turno
- Reportes por rango de fechas
- Configuracion lista para PostgreSQL

## Desarrollo local en IntelliJ

1. Abre IntelliJ IDEA.
2. Selecciona `Open` y elige la carpeta `CajeroJava`.
3. Espera a que IntelliJ detecte el `pom.xml` y cargue Maven.
4. Ejecuta la clase `CajeroPosApplication` con el perfil `dev`.
5. Abre `http://localhost:8080`.

## Usuarios de prueba

- `admin` / `Admin123*`
- `cajero` / `Caja123*`
- `supervisor` / `Super123*`

## Modulos incluidos

- `Dashboard`: resumen de ventas del dia y ultimas transacciones
- `Caja`: seleccion de productos, carrito y cierre de venta
- `Productos`: creacion de productos y consulta del catalogo
- `Inventario`: descuento automatico de stock al vender
- `Turnos`: apertura y cierre de caja
- `Reportes`: consulta comercial por fechas
- `API REST`: base para conectar un frontend independiente

## Desarrollo local

- Motor: H2 en archivo local
- Consola: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/cajero-dev`

## Produccion en internet

Para publicar la aplicacion en la web normal necesitas:

- Un hosting o VPS
- Una base de datos PostgreSQL
- Un dominio opcional
- Variables de entorno para produccion

Variables principales:

- `SPRING_PROFILES_ACTIVE=prod`
- `PORT=8080`
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
- `DB_SSL_MODE`
- `APP_BASE_URL`

La configuracion de produccion ya esta en [application-prod.yml](/C:/Users/SEBASTIAN/Desktop/CajeroJava/src/main/resources/application-prod.yml).

## Despliegue con Docker

1. En el servidor instala Docker.
2. Configura variables de entorno o ajusta `docker-compose.yml`.
3. Ejecuta:

```bash
docker compose up --build -d
```

La app quedara lista para exponerla con dominio o proxy reverso.

## Despliegue sin Docker

1. Genera el jar:

```bash
mvn clean package -DskipTests
```

2. Ejecuta en el servidor:

```bash
java -Dspring.profiles.active=prod -jar target/cajero-pos-0.0.1-SNAPSHOT.jar
```

Tambien dejé un [Procfile](/C:/Users/SEBASTIAN/Desktop/CajeroJava/Procfile) para plataformas tipo Render o Railway.

## Acceso publico web

Si la vas a publicar en internet de verdad, la recomendacion es:

- App Spring Boot corriendo en un servidor o plataforma cloud
- PostgreSQL gestionado o en otro contenedor
- Nginx o el proveedor cloud manejando HTTPS
- Un dominio apuntando a la app

La app ya quedó lista para eso a nivel de configuracion.

## API base disponible

- `GET /api/v1/products`
- `GET /api/v1/cash-register/summary`
- `GET /api/v1/cash-register/change-preview?total=25000&amountReceived=30000`
- `GET /api/v1/reports/summary?startDate=2026-04-01&endDate=2026-04-01`

Estas rutas ya dejan preparado el backend para migrar luego a un frontend con React, Vue o Angular.

## Siguientes pasos recomendados

- Montar frontend React consumiendo la API
- Agregar subida de imagenes de productos
- Implementar clientes y reservas de mesa
- Agregar facturacion formal y exportes PDF
- Automatizar despliegue CI/CD
