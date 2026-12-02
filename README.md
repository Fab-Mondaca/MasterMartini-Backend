# Martini Food Labs · Backend

Microservicios **Spring Boot** de la aplicación Android *Martini Food Labs*, desarrollada para **Master Martini Chile SPA** (Evaluación 3 · DSY1105 · Duoc UC).

- Frontend (app Android): https://github.com/Fab-Mondaca/MasterMartini-Fronted
- Backend (este repositorio): https://github.com/Fab-Mondaca/MasterMartini-Backend
- Historial de commits de desarrollo (versiones anteriores de la app): https://github.com/Fab-Mondaca/Proyecto_DesarrolloAppMovil

## Índice

1. [Integrante](#integrante)
2. [¿De qué trata el proyecto?](#de-qué-trata-el-proyecto)
3. [Microservicios](#microservicios)
4. [Endpoints](#endpoints)
5. [Reglas de negocio](#reglas-de-negocio)
6. [Seguridad (JWT)](#seguridad-jwt)
7. [Tecnologías usadas](#tecnologías-usadas)
8. [Requisitos](#requisitos)
9. [Configuración](#configuración)
10. [Cómo ejecutar el backend](#cómo-ejecutar-el-backend)
11. [Probar con Swagger o curl](#probar-con-swagger-o-curl)
12. [Uso desde la app Android](#uso-desde-la-app-android)
13. [Pruebas unitarias](#pruebas-unitarias)
14. [Estructura del repositorio](#estructura-del-repositorio)
15. [Limitaciones y trabajo futuro](#limitaciones-y-trabajo-futuro)

## Integrante

| Nombre         | Rol                                         |
| -------------- | ------------------------------------------- |
| Fabián Mondaca | Desarrollo completo (app Android y backend) |

## ¿De qué trata el proyecto?

Master Martini Chile SPA necesita información **segmentada y actualizada** de los perfiles e intereses de sus usuarios para futuras acciones de contacto e invitaciones a eventos. La app ofrece un catálogo de recetas, videos técnicos y cursos de pastelería, chocolatería y panadería; este backend entrega las cuentas de usuario, el catálogo, los guardados y la encuesta de intereses que alimentan esa segmentación.

## Microservicios

El backend se divide por **área de negocio**. Cada servicio es un proyecto Maven independiente, con su propia base de datos MySQL y su propio puerto.

| Servicio        | Puerto   | Base de datos   | Responsabilidad                                                    | Consumido por la app |
| --------------- | -------- | --------------- | ------------------------------------------------------------------ | -------------------- |
| `ms-usuarios`   | **8090** | `mm_usuarios`   | Registro, login (firma el JWT), perfil y administración de cuentas | Sí                   |
| `ms-contenidos` | **8091** | `mm_contenidos` | Catálogo de recetas, videos y cursos, con filtros                  | Sí                   |
| `ms-guardados`  | **8092** | `mm_guardados`  | "Mis guardados" con nota personal                                  | No (siguiente etapa) |
| `ms-intereses`  | **8093** | `mm_intereses`  | Encuesta de intereses y segmentos para marketing                   | No (siguiente etapa) |

Comunicación entre servicios: `ms-guardados` consulta por HTTP (`RestClient`) a `ms-contenidos` (`GET /api/v1/contenidos/{id}/exists`) antes de guardar. Si el catálogo está caído responde `503`.

> Los puertos están en el rango 8090 porque la red del Duoc bloquea hasta el 8082. Se cambian en `server.port` de cada `application.properties`.

## Endpoints

Prefijo común: `/api/v1`. Todos los servicios exponen `GET /estado` (público) → `{"estado":"ok","servicio":"ms-..."}`. Las rutas protegidas requieren `Authorization: Bearer <token>`.

### ms-usuarios · puerto 8090

| Método y ruta            | Acceso  | Descripción                                   |
| ------------------------ | ------- | --------------------------------------------- |
| `POST /auth/registro`    | público | Crea un cliente y devuelve `{token, usuario}` |
| `POST /auth/login`       | público | Inicia sesión y devuelve `{token, usuario}`   |
| `GET /usuarios/me`       | sesión  | Mis datos                                     |
| `PUT /usuarios/me`       | sesión  | Edita nombre y teléfono                       |
| `DELETE /usuarios/me`    | sesión  | Elimina mi cuenta                             |
| `GET /usuarios`          | ADMIN   | Lista las cuentas                             |
| `PUT /usuarios/{id}/rol` | ADMIN   | Cambia el rol (`CLIENTE` / `ADMIN`)           |

### ms-contenidos · puerto 8091

| Método y ruta                                           | Acceso  | Descripción                                                          |
| ------------------------------------------------------- | ------- | -------------------------------------------------------------------- |
| `GET /contenidos?tipo=&categoria=&nivel=&texto=&orden=` | público | Lista con filtros (`orden`: `destacados`, `alfabetico`, `masCortos`) |
| `GET /contenidos/destacados`                            | público | Contenidos destacados                                                |
| `GET /contenidos/novedades`                             | público | Contenidos nuevos                                                    |
| `GET /contenidos/categorias`                            | público | Categorías con cantidad                                              |
| `GET /contenidos/{id}`                                  | público | Detalle (ingredientes, pasos, módulos)                               |
| `GET /contenidos/{id}/exists`                           | público | `true` / `false` (lo usa ms-guardados)                               |
| `POST /contenidos/{id}/visitas`                         | público | Suma una visita                                                      |
| `POST /contenidos`                                      | ADMIN   | Crea contenido                                                       |
| `PUT /contenidos/{id}`                                  | ADMIN   | Edita contenido                                                      |
| `PUT /contenidos/{id}/destacado`                        | ADMIN   | Marca o desmarca destacado                                           |
| `DELETE /contenidos/{id}`                               | ADMIN   | Elimina contenido                                                    |

### ms-guardados · puerto 8092

| Método y ruta              | Acceso | Descripción                             |
| -------------------------- | ------ | --------------------------------------- |
| `GET /guardados`           | sesión | Mis guardados (el más reciente primero) |
| `POST /guardados`          | sesión | Guarda `{"contenidoId":3}`              |
| `PUT /guardados/{id}/nota` | sesión | Cambia la nota (máx. 120 caracteres)    |
| `DELETE /guardados/{id}`   | sesión | Quita un guardado propio                |
| `DELETE /guardados/mios`   | sesión | Quita todos mis guardados               |

### ms-intereses · puerto 8093

| Método y ruta              | Acceso | Descripción                                                   |
| -------------------------- | ------ | ------------------------------------------------------------- |
| `GET /intereses/mios`      | sesión | Mi encuesta (`404` si aún no la respondo)                     |
| `PUT /intereses/mios`      | sesión | Crea o actualiza mi encuesta                                  |
| `GET /intereses/segmentos` | ADMIN  | Totales por categoría, tipo de negocio, tamaño e invitaciones |

### Formato de errores (igual en los 4)

```
{"error": "Revisa los datos ingresados", "campos": {"correo": "Correo inválido"}}
```

`400` validación · `401` sin sesión · `403` sin permiso · `404` no existe · `409` duplicado · `503` servicio dependiente caído.

## Reglas de negocio

- **Cuentas:** el correo es único y se guarda en minúsculas; la contraseña se guarda con **BCrypt**; nunca se devuelve el hash. El administrador no puede eliminarse ni cambiarse el rol.
- **Validaciones de registro** (las mismas que la app): nombre de al menos 3 letras y sin números, correo con formato válido, teléfono chileno (`+56 9 XXXX XXXX`), RUT de empresa con dígito verificador (módulo 11), tipo de negocio obligatorio, contraseña de 6+ caracteres con al menos un número.
- **Catálogo:** un curso necesita al menos un módulo y su duración es la suma de los módulos; recetas y videos necesitan `videoUrl`; la categoría debe ser una de: Chocolatería, Pastelería, Heladería, Bollería, Masas, Empanadas, Galletería. La búsqueda por texto ignora tildes y mayúsculas.
- **Guardados:** el usuario sale **siempre del token**, nunca del cuerpo; no se puede guardar dos veces el mismo contenido (`409`); un guardado ajeno responde `404`.
- **Intereses:** una encuesta por usuario (se actualiza, no se duplica); al menos una categoría; el tipo de negocio se toma del token.
- **Datos de ejemplo:** `ms-contenidos` carga al iniciar los 14 contenidos de la app (ids 1–14) si la tabla está vacía; `ms-usuarios` crea `admin@mastermartini.local` si existe la variable `ADMIN_PASSWORD`.

## Seguridad (JWT)

- Solo **ms-usuarios firma** el token (HS256, dura 1 hora). Los otros tres lo **validan** con el mismo `JWT_SECRET`.
- Contenido del token: `sub` = id de usuario, `correo`, `rol` (`CLIENTE`/`ADMIN`) y `tipoNegocio`.
- Los endpoints de administración usan `@PreAuthorize("hasRole('ADMIN')")`.
- Sesión sin estado (stateless) y CSRF desactivado, porque la API es consumida por una app móvil con token.

## Tecnologías usadas

- Java 17, Spring Boot 3.3.5
- Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation
- MySQL 8 (una base por servicio)
- JWT con jjwt 0.12.6 · BCrypt
- springdoc-openapi (Swagger UI)
- Lombok
- JUnit 5 + Mockito

## Requisitos

- JDK 17 o superior
- Maven 3.9+ (o el wrapper `./mvnw` incluido en cada servicio, o IntelliJ IDEA)
- MySQL 8 (por ejemplo XAMPP)

## Configuración

1. Crear las bases de datos y usuarios ejecutando una vez `db/crear-bases.sql` (cambia las claves `CLAVE_xxx`). Las tablas las crea Hibernate al arrancar.
2. Definir las variables de entorno (la plantilla está en `.env.example`):

| Variable                 | Servicio      | Descripción                                                                             |
| ------------------------ | ------------- | --------------------------------------------------------------------------------------- |
| `JWT_SECRET`             | los 4         | Secreto en base64 de al menos 32 bytes (`openssl rand -base64 48`). **Igual en los 4.** |
| `USUARIOS_DB_PASSWORD`   | ms-usuarios   | Clave del usuario MySQL `mm_usuarios`                                                   |
| `CONTENIDOS_DB_PASSWORD` | ms-contenidos | Clave de `mm_contenidos`                                                                |
| `GUARDADOS_DB_PASSWORD`  | ms-guardados  | Clave de `mm_guardados`                                                                 |
| `INTERESES_DB_PASSWORD`  | ms-intereses  | Clave de `mm_intereses`                                                                 |
| `ADMIN_PASSWORD`         | ms-usuarios   | Clave del administrador (opcional)                                                      |
| `CONTENIDOS_URL`         | ms-guardados  | URL de ms-contenidos (por defecto `http://localhost:8091`)                              |

Los secretos **no se suben al repositorio**.

## Cómo ejecutar el backend

Con MySQL encendido y las variables cargadas (en PowerShell: `$env:JWT_SECRET = "..."`, etc.), en este orden (una terminal por servicio):

```
cd ms-usuarios    && ./mvnw spring-boot:run   # 8090
cd ms-contenidos  && ./mvnw spring-boot:run   # 8091
cd ms-guardados   && ./mvnw spring-boot:run   # 8092
cd ms-intereses   && ./mvnw spring-boot:run   # 8093
```

Comprobar que están vivos:

```
curl http://localhost:8090/api/v1/estado
curl http://localhost:8091/api/v1/estado
curl http://localhost:8092/api/v1/estado
curl http://localhost:8093/api/v1/estado
```

## Probar con Swagger o curl

Swagger de cada servicio: `http://localhost:<puerto>/doc/swagger-ui.html` (botón **Authorize** para pegar el token).

```
# 1) Registro (devuelve el token)
curl -X POST http://localhost:8090/api/v1/auth/registro -H "Content-Type: application/json" \
  -d '{"nombre":"Ana Perez","correo":"ana@correo.cl","telefono":"+56912345678","rutEmpresa":"12.345.678-5","tipoNegocio":"Panaderia","password":"abc123"}'

# 2) Catálogo (público)
curl "http://localhost:8091/api/v1/contenidos?tipo=CURSO"

# 3) Guardar un contenido (con el token del paso 1)
curl -X POST http://localhost:8092/api/v1/guardados -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" -d '{"contenidoId":3}'

# 4) Encuesta de intereses
curl -X PUT http://localhost:8093/api/v1/intereses/mios -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"tamanoNegocio":"PEQUENO","categorias":["Chocolatería"],"tiposPreferidos":["CURSO"],"aceptaInvitaciones":true}'
```

Casos comprobados en Swagger: registro (201), registro repetido (409), RUT inválido (400 con `campos`), login, `GET /usuarios/me` con token (200), catálogo (14 contenidos) y filtro `?tipo=CURSO`.

## Uso desde la app Android

La app consume hoy `ms-usuarios` (registro y login) y `ms-contenidos` (catálogo). `ms-guardados` y `ms-intereses` están listos en el backend y se pueden probar con Swagger, pero la app todavía no los llama.

| Dónde corre la app         | URL base de ms-usuarios                                                                      |
| -------------------------- | -------------------------------------------------------------------------------------------- |
| Emulador de Android Studio | `http://10.0.2.2:8090/`                                                                      |
| Celular por USB            | `adb reverse tcp:8090 tcp:8090` (y lo mismo con 8091) → `http://localhost:8090/`             |
| Celular por Wi-Fi          | `http://<IP del PC>:8090/` (misma red)                                                       |

Android bloquea HTTP sin cifrar: la app declara `android:usesCleartextTraffic="true"` (solo para desarrollo). Cada servicio usa su propio puerto, por lo que la app crea un cliente Retrofit por servicio y un interceptor que agrega el token a cada petición.

## Pruebas unitarias

Se ejecutan dentro de cada servicio y **no necesitan base de datos** (usan Mockito):

```
cd ms-usuarios && ./mvnw test
```

| Servicio      | Qué se prueba                                                                                               |
| ------------- | ----------------------------------------------------------------------------------------------------------- |
| ms-usuarios   | Dígito verificador del RUT; registro con correo repetido (409) y RUT inválido (400); login incorrecto (401) |
| ms-contenidos | Filtro por tipo y categoría; búsqueda sin tildes; orden; reglas de cursos, recetas y categorías             |
| ms-guardados  | Contenido inexistente (404), duplicado (409), nota larga (400), catálogo caído (503), guardado ajeno (404)  |
| ms-intereses  | Categoría inválida; sin encuesta (404); actualización sin duplicar; conteo de segmentos                     |

## Estructura del repositorio

```
.
├── ms-usuarios/ · ms-contenidos/ · ms-guardados/ · ms-intereses/
│   └── src/main/java/cl/martini/<servicio>/
│       ├── controller/   endpoints REST
│       ├── service/      reglas de negocio
│       ├── repository/   interfaces JPA
│       ├── model/        entidades
│       ├── dto/          objetos de entrada y salida (records con validaciones)
│       ├── security/     JwtService, JwtFilter, SecurityConfig
│       ├── exception/    errores y manejador global
│       └── config/       datos de ejemplo y OpenAPI
├── db/                   crear-bases.sql
├── .env.example          plantilla de variables de entorno
└── README.md
```

## Limitaciones y trabajo futuro

- Los servicios se ejecutan en el computador local; no hay despliegue en la nube.
- La comunicación es HTTP sin cifrar (solo desarrollo); en producción se usaría HTTPS.
- La app aún no consume `ms-guardados` ni `ms-intereses`.
- `ms-intereses` entrega totales de segmentación; el envío automático de invitaciones queda como mejora futura.
- Las tablas se crean con `ddl-auto=update`; en producción se usarían migraciones (Flyway).
