# BoxPark

Sistema web universitario de gestión de estacionamiento. Registra vehículos y jornadas, asigna plazas, calcula cobros por tiempo y genera boletas internas imprimibles. El panel resume ingresos, ocupación y estadías prolongadas.

## Módulos

| Módulo | Funciones |
| --- | --- |
| Panel | Ingresos del día, ocupación y vehículos con mayor permanencia. |
| Mapa y estadías | Croquis interactivo de 24 plazas, compatibilidad por tamaño y códigos de estadía. |
| Vehículos | Alta, búsqueda, filtros por marca, color, tipo y estado, edición, desactivación y reactivación del catálogo. |
| Tarifario | Cinco categorías con tarifa inicial de S/ 1.00 por hora. Edición para administradores. |
| Cobros y boletas | Salida, pago con efectivo, Yape, Plin o tarjeta, vuelto y comprobante imprimible. |
| Asistencia y empleados | Apertura y cierre de jornadas. Alta y gestión de acceso para administradores. |
| Historial | Consulta de estadías por placa, código, plaza o fecha. |

## Instalación local

1. Instala JDK 21 o compatible y MySQL 8.4. Abre la carpeta que contiene `pom.xml` en Apache NetBeans.
2. Abre [database/boxpark.sql](database/boxpark.sql) en MySQL Workbench y ejecútalo con una cuenta que tenga permiso para crear tablas. El script crea la base, las tablas y los datos ficticios. Se puede volver a ejecutar sobre la misma versión sin borrar registros.
3. Usa una cuenta de MySQL con acceso de lectura y escritura a `boxpark`. Puedes crearla con una cuenta administradora si todavía no existe:

   ```sql
   CREATE USER 'boxpark_app'@'localhost' IDENTIFIED BY 'REEMPLAZA_CON_TU_CLAVE';
   GRANT SELECT, INSERT, UPDATE, DELETE ON boxpark.* TO 'boxpark_app'@'localhost';
   ```

4. Crea `config/application.properties` al lado de `pom.xml`, desde donde se ejecutará Maven. Git ignora ese archivo.

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/boxpark
   spring.datasource.username=boxpark_app
   spring.datasource.password=REEMPLAZA_CON_TU_CLAVE
   server.port=8081
   ```

5. En NetBeans, ejecuta el objetivo Maven `spring-boot:run`. También puedes empaquetarlo con `./mvnw package` en Linux o `mvnw.cmd package` en Windows y ejecutar `java -jar target/boxpark-0.0.1-SNAPSHOT.war` desde la raíz. Abre [localhost:8081/login](http://localhost:8081/login).

### Cuentas web de demostración

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `BoxPark!2026` | Administrador |
| `operador` | `Operador!2026` | Operador |

También puedes entrar con `lucia.paredes`, `mateo.salas`, `camila.torres`, `diego.ramirez`, `sofia.medina` o `andres.vega`. Son cuentas de operador con contraseña de demostración `Turno!2026`. En una base existente, puedes volver a ejecutar el SQL para incorporarlas.

## Recorrido de demostración

1. Inicia la jornada en **Asistencia**.
2. Registra un vehículo en **Vehículos** o selecciona una de las placas de ejemplo.
3. En **Mapa y estadías**, asigna una plaza compatible. Usa `A-01` para motos o `D-04` para una miniván.
4. Busca el vehículo por placa o consulta su código en el plano. Luego abre **Cobros y boletas**, registra la salida y consulta la boleta.
5. Revisa los ingresos en **Inicio** y finaliza tu jornada.

La estadía conserva la tarifa de entrada. El total se calcula por segundo y se redondea a céntimos. Una visita de 90 minutos a S/ 1.00 por hora cuesta S/ 1.50. El pago y el cierre de la estadía se guardan juntos. La boleta es un comprobante interno académico.

## Estructura

- `src/main/java/com/boxpark/app` contiene los controladores Spring MVC, el acceso por sesión y el servicio transaccional.
- `src/main/webapp/WEB-INF` contiene las páginas JSP, los fragmentos y las etiquetas reutilizables.
- `src/main/resources/static/assets` contiene CSS, JavaScript y el fondo del login.
- `database/boxpark.sql` contiene el esquema y los datos iniciales.

El proyecto usa Spring Boot 4.2, Spring MVC, JSP/JSTL, MySQL Connector/J y Maven. Spring configura el `DataSource` y el servicio ejecuta consultas parametrizadas mediante `JdbcTemplate`.
