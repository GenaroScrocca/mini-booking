# Mini-Booking

Mini-Booking es un proyecto académico de reservas de alojamientos. El catálogo público permite consultar propiedades y filtrar por ciudad, categoría y fechas. Los usuarios autenticados pueden crear, consultar, modificar y cancelar sus reservas. El panel administrativo permite gestionar propiedades con permisos según el rol y el propietario.

## Tecnologías y arquitectura

- El backend usa Java 17, Spring Boot 3.5.14, Maven Wrapper y Spring Data JPA con Hibernate.
- La base de datos es MySQL 8.
- El frontend usa React, Vite, React Router y Axios.
- La API se documenta con Swagger/OpenAPI y se prueba con JUnit 5, Mockito y Spring MockMvc.

```text
React / Axios ──HTTP──> API REST
                         │
                    Controladores
                         │
                      Servicios
                         │
                     Repositorios
                         │
                   JPA / Hibernate
                         │
                       MySQL
```

Los controladores reciben las peticiones y validan sus datos. Los servicios aplican las reglas de negocio y de propiedad. Los repositorios consultan y guardan las entidades. Un interceptor de Spring MVC verifica la sesión y los permisos de las rutas protegidas antes de ejecutar el controlador.

## Autenticación y sesión

| Endpoint | Comportamiento |
| --- | --- |
| `POST /api/auth/register` | Crea una cuenta con rol `CLIENTE` y guarda la contraseña como hash BCrypt. |
| `POST /api/auth/login` | Verifica la contraseña con BCrypt, reemplaza la sesión anterior y establece una nueva `HttpSession`. |
| `GET /api/auth/me` | Devuelve el usuario de la sesión vigente sin su contraseña. El frontend lo consulta al iniciar o recargar. Responde `401` si falta una sesión válida. |
| `POST /api/auth/logout` | Invalida la sesión en el servidor. |

El navegador envía la cookie de sesión con Axios. La cookie es `HttpOnly`, usa `SameSite=Lax` y la sesión vence tras 30 minutos de inactividad. El servidor recupera el ID de la sesión y consulta el rol actual del usuario en MySQL. Las peticiones de escritura requieren `X-Mini-Booking: 1` como protección CSRF y CORS permite credenciales desde los orígenes locales configurados. Axios agrega el encabezado automáticamente.

## Roles y permisos

| Operación | `CLIENTE` | `ADMIN` | `SUPER_ADMIN` |
| --- | --- | --- | --- |
| Consultar catálogo, detalle y filtros | Sí | Sí | Sí |
| Crear, consultar, modificar y cancelar reservas propias | Sí | Sí | Sí |
| Acceder al panel administrativo | No | Sí | Sí |
| Crear propiedades | No | Sí | Sí |
| Consultar el catálogo de gestión | No | Solo propiedades propias | Todas |
| Editar y eliminar propiedades | No | Solo propiedades propias | Todas |
| Crear, editar o eliminar categorías y ciudades | No | No | Sí |

El catálogo, las categorías y las ciudades se pueden consultar también sin iniciar sesión. El registro público asigna siempre `CLIENTE`. La administración de usuarios y las escrituras de roles vía API están reservadas a `SUPER_ADMIN`.

### Propiedades y reservas

- **Propiedades.** `Producto` tiene una relación JPA `ManyToOne` con `Usuario` mediante `productos.propietario_id`. El backend asigna como propietario a quien crea la propiedad y conserva esa asignación en las actualizaciones. La columna admite `NULL` para alojamientos anteriores a la incorporación de propietarios. Mientras estén sin asignar, solo `SUPER_ADMIN` puede gestionarlos.
- **Reservas.** La identidad autenticada determina el titular al crear una reserva y acota la consulta, modificación y cancelación a las reservas propias, incluso para administradores. La fecha de salida debe ser posterior a la de entrada. Para un mismo alojamiento, la salida de una reserva puede coincidir con la entrada de la siguiente.
- **Respuestas de la API.** `401 Unauthorized` indica que la operación necesita una sesión válida. `403 Forbidden` indica que el rol o la propiedad del recurso impiden la operación. `409 Conflict` señala un conflicto de negocio, como fechas superpuestas o un intento de eliminar una propiedad con reservas.

## Puesta en marcha desde cero

### 1. Requisitos

- JDK 17 disponible en `PATH` y `JAVA_HOME` configurado.
- Node.js compatible con el Vite incluido, versión 20.19.x o 22.12 en adelante, y npm.
- MySQL Server 8 en ejecución. Los ejemplos usan el puerto local `3306`.
- Conexión a Internet para descargar las dependencias en la primera ejecución. Los ejemplos de terminal usan PowerShell 7.

### 2. Crear la base y configurar la conexión

Conectate a MySQL desde Workbench o desde la terminal con un usuario que pueda crear la base y conceder permisos. Por ejemplo, el cliente de MySQL puede solicitar la contraseña de administración al conectarse.

```powershell
mysql --host=localhost --port=3306 --user=root --password
```

Ejecutá estas sentencias para una instalación nueva y reemplazá el valor entre ángulos por una contraseña local elegida por vos.

```sql
CREATE DATABASE IF NOT EXISTS mini_booking CHARACTER SET utf8mb4;
CREATE USER 'mini_booking_app'@'localhost' IDENTIFIED BY '<clave_mysql_local>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
    ON mini_booking.* TO 'mini_booking_app'@'localhost';
```

Si ya tenés un usuario local con permisos equivalentes sobre la base, usá ese usuario. Desde la raíz del repositorio, configurá la conexión para la terminal donde vas a iniciar el backend.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/mini_booking?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:SPRING_DATASOURCE_USERNAME = 'mini_booking_app'
$env:SPRING_DATASOURCE_PASSWORD = Read-Host 'Contraseña de MySQL' -MaskInput
```

Hibernate crea o actualiza las tablas al arrancar. Los roles `CLIENTE`, `ADMIN` y `SUPER_ADMIN` se cargan por nombre si faltan.

### 3. Activar el perfil local de demostración

En una base vacía, el perfil `demo` crea cinco cuentas y doce propiedades. Definí una contraseña distinta de 8 a 72 bytes para cada cuenta nueva. Las contraseñas se ingresan en la terminal, se guardan en MySQL como hashes BCrypt y las mismas claves sirven para iniciar sesión después.

| Variable de entorno | Cuenta o propósito |
| --- | --- |
| `MINIBOOKING_DEMO_SUPER_ADMIN_EMAIL` | Email del `SUPER_ADMIN`. Es opcional y el valor por defecto es `superadmin@minibooking.com`. |
| `MINIBOOKING_DEMO_SUPER_ADMIN_PASSWORD` | Contraseña del `SUPER_ADMIN` al crear la cuenta. |
| `MINIBOOKING_DEMO_ADMIN1_PASSWORD` | Contraseña de `admin1@minibooking.com`. |
| `MINIBOOKING_DEMO_ADMIN2_PASSWORD` | Contraseña de `admin2@minibooking.com`. |
| `MINIBOOKING_DEMO_ADMIN3_PASSWORD` | Contraseña de `admin3@minibooking.com`. |
| `MINIBOOKING_DEMO_CLIENTE_PASSWORD` | Contraseña de `cliente@minibooking.com`. |

En la misma terminal del backend, ingresá las claves y arrancá con Maven Wrapper.

```powershell
$env:MINIBOOKING_DEMO_SUPER_ADMIN_PASSWORD = Read-Host 'Contraseña demo SUPER_ADMIN' -MaskInput
$env:MINIBOOKING_DEMO_ADMIN1_PASSWORD = Read-Host 'Contraseña demo ADMIN 1' -MaskInput
$env:MINIBOOKING_DEMO_ADMIN2_PASSWORD = Read-Host 'Contraseña demo ADMIN 2' -MaskInput
$env:MINIBOOKING_DEMO_ADMIN3_PASSWORD = Read-Host 'Contraseña demo ADMIN 3' -MaskInput
$env:MINIBOOKING_DEMO_CLIENTE_PASSWORD = Read-Host 'Contraseña demo CLIENTE' -MaskInput

.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=demo'
```

En Linux o macOS, exportá las mismas variables en tu terminal y usá `./mvnw spring-boot:run -Dspring-boot.run.profiles=demo`.

La carga de demo primero inicializa los roles y luego completa las cuentas y el catálogo en una transacción. Al reiniciar, reutiliza los registros existentes. Si configurás el email de un usuario existente como `SUPER_ADMIN`, ese usuario ya debe tener ese rol. Las contraseñas de cuentas existentes se conservan. Si se suministra una contraseña para una de ellas, el loader verifica que coincida.

Después de la primera carga se puede iniciar con `.\mvnw.cmd spring-boot:run` (`./mvnw spring-boot:run` en Linux o macOS). Los datos ya están en MySQL. En una base vacía con el perfil normal se cargan solo las seis propiedades originales, mientras que las cuentas de demo se aprovisionan únicamente con el perfil `demo`.

### 4. Iniciar el frontend

Abrí otra terminal en la raíz del repositorio.

```powershell
cd frontend
npm ci
npm run dev
```

Abrí el frontend con el nombre `localhost` para que los orígenes coincidan con la configuración de CORS y cookies. Si el puerto `5173` está ocupado, liberalo antes de arrancar Vite.

| Servicio | URL |
| --- | --- |
| Frontend | [http://localhost:5173](http://localhost:5173) |
| Backend | [http://localhost:8080](http://localhost:8080) |
| Swagger/OpenAPI | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |

Para probar rutas protegidas en Swagger, ejecutá primero `POST /api/auth/login` en la interfaz del mismo navegador. Swagger documenta `X-Mini-Booking` en las operaciones de escritura. Usá el valor `1`.

## Catálogo de demostración

| Cuenta en una instalación nueva | Cantidad | Alojamientos |
| --- | ---: | --- |
| `superadmin@minibooking.com` | 6 | Departamento céntrico, Casa con patio, Villa Turistica, Cabaña Bosque Andino, Loft Urbano Mendoza y Casa del Mar |
| `admin1@minibooking.com` | 2 | Penthouse Puerto Madero y Departamento Palermo Soho |
| `admin2@minibooking.com` | 2 | Chalet Patagonia y Cabaña Lago Escondido |
| `admin3@minibooking.com` | 2 | Villa Viñedos y Casa frente al mar |
| `cliente@minibooking.com` | 0 | — |
| **Total** | **12** | |

Desde el inicio se puede navegar el catálogo completo. En el panel, cada `ADMIN` ve únicamente sus dos propiedades y `SUPER_ADMIN` ve las doce. Las imágenes son ilustrativas y se sirven desde URLs externas.

## Pruebas

**49 pruebas automatizadas del backend aprobadas.** La suite incluye pruebas unitarias, pruebas de permisos y sesión mediante HTTP simulado, y una prueba de integración que conecta con MySQL y verifica el arranque, el catálogo público y Swagger.

Con MySQL iniciado y las variables de conexión configuradas, ejecutá desde la raíz con el perfil normal.

```powershell
.\mvnw.cmd test
```

Desde `frontend`, ejecutá las verificaciones del cliente.

```powershell
npm run build
npm run lint
```

## Alcance académico

La entrega está pensada para una instancia local. Las sesiones viven en memoria y el usuario debe volver a iniciar sesión tras reiniciar el backend. Los roles se verifican en el servidor y el perfil `demo` está destinado al entorno de evaluación. El despliegue público, HTTPS de producción, las sesiones distribuidas, la recuperación de contraseñas y los pagos quedan fuera del alcance.
