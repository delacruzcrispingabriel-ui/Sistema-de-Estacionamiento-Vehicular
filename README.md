# BoxPark

Sistema universitario de gestión de estacionamiento con **24 plazas**. Permite registrar vehículos, asignar plazas, calcular cobros por tiempo, emitir boletas internas y marcar la asistencia del personal.

## Módulos

| Módulo | Qué permite hacer |
| --- | --- |
| Panel | Ver ingresos del día, ocupación y vehículos con mayor permanencia. |
| Mapa y estadías | Asignar una de las 24 plazas compatibles con el vehículo y generar un código por visita. |
| Vehículos | Registrar, editar y desactivar vehículos. Buscar por texto y filtrar por marca, color, tipo o estado. |
| Tarifario | Consultar cinco categorías ilustradas y actualizar sus tarifas por hora con una cuenta administradora. |
| Cobros y boletas | Registrar la salida y el pago, calcular el vuelto e imprimir una boleta interna. |
| Asistencia y empleados | Abrir y cerrar jornadas, gestionar cuentas y controlar el acceso mediante roles. |
| Historial | Consultar estadías por placa, código, plaza o fecha. |

## Arquitectura y tecnologías

BoxPark es una aplicación web **MVC**. El navegador envía una solicitud a Spring MVC. Los controladores reciben los datos y llaman a `ParkingService`, que aplica las reglas de negocio y consulta MySQL con `JdbcTemplate`. El controlador entrega el resultado a una vista JSP, que genera la página HTML.

- **Servidor:** Java 21, Spring Boot 4.2 y Spring MVC. Tomcat integrado ejecuta la aplicación, empaquetada como WAR con Maven.
- **Interfaz:** JSP y JSTL para las vistas, con HTML, CSS y JavaScript para los formularios, el croquis y la impresión.
- **Datos:** MySQL 8.4, MySQL Connector/J y un `DataSource` configurado por Spring Boot. El cobro y el cierre de la estadía se guardan en una sola transacción.

| Carpeta | Contenido |
| --- | --- |
| `src/main/java/com/boxpark/app` | Controladores, acceso por sesión y servicio de estacionamiento. |
| `src/main/webapp/WEB-INF` | Vistas JSP, fragmentos y etiquetas reutilizables. |
| `src/main/resources/static/assets` | Estilos, JavaScript e imágenes. |
| `database` | Esquema MySQL y datos de demostración. |

## Instalación local

1. Descarga o clona el repositorio. Instala **JDK 21** y **MySQL Server 8.4**. Puedes usar **MySQL Workbench** para ejecutar el SQL y **Apache NetBeans** para abrir el proyecto con Maven.
2. Conéctate a MySQL con tu cuenta administradora e importa [`database/boxpark.sql`](database/boxpark.sql). Luego crea el usuario de la aplicación con una contraseña propia. Si ya existe, conserva su clave y ejecuta solo el `GRANT`.

   ```sql
   CREATE USER 'boxpark_app'@'localhost' IDENTIFIED BY 'TU_CLAVE_MYSQL';
   GRANT SELECT, INSERT, UPDATE, DELETE ON boxpark.* TO 'boxpark_app'@'localhost';
   ```

3. Crea `config/application.properties` al lado de `pom.xml`, dentro de la carpeta `config`. Usa la misma clave que asignaste a `boxpark_app`. Git ignora ese archivo.

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/boxpark
   spring.datasource.username=boxpark_app
   spring.datasource.password=TU_CLAVE_MYSQL
   server.port=8081
   ```

4. Con MySQL iniciado, ejecuta **Run Maven → Goals… → `spring-boot:run`** en NetBeans. Desde la carpeta que contiene `pom.xml`, también puedes usar Maven Wrapper:

   | Sistema | Comando |
   | --- | --- |
   | Windows (PowerShell) | `.\mvnw.cmd spring-boot:run` |
   | Linux o macOS | `bash ./mvnw spring-boot:run` |

5. Cuando aparezca `Started BoxparkApplication`, abre [http://localhost:8081/login](http://localhost:8081/login). Usa una de las cuentas de la tabla para entrar a la página.

### Cuentas de demostración

| Usuario en BoxPark | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `BoxPark!2026` | Administrador |
| `operador` | `Operador!2026` | Operador |
| `lucia.paredes`, `mateo.salas`, `camila.torres`, `diego.ramirez`, `sofia.medina`, `andres.vega` | `Turno!2026` | Operador |

Para probar los módulos, inicia una jornada en **Asistencia**, asigna una plaza desde **Mapa y estadías** y localiza el vehículo en **Vehículos**. Registra su salida en **Cobros y boletas**, revisa el comprobante y finaliza la jornada. A S/ 1.00 por hora, una estadía de 90 minutos cuesta S/ 1.50.
