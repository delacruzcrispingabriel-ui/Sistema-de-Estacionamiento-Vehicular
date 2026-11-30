# BoxPark

BoxPark es un proyecto universitario para gestionar un estacionamiento de **24 plazas**. Desde el navegador, el personal registra entradas y salidas, ubica vehículos en el croquis, cobra por tiempo y marca su asistencia.

[Abrir desde otra PC](#abrir-desde-otra-pc-sin-instalar-nada) · [Instalar el servidor](#instalar-el-servidor) · [Cuentas de demostración](#cuentas-web-de-demostración)

## Abrir desde otra PC sin instalar nada

En la otra PC solo hace falta **un navegador**. Una computadora anfitriona ejecuta BoxPark y MySQL. Todas las computadoras que abran la misma dirección verán los mismos datos.

1. En la **PC anfitriona**, inicia MySQL y BoxPark. Comprueba que abre en [localhost:8081/login](http://localhost:8081/login).
2. Conecta ambas computadoras a la **misma red local**, por Wi-Fi o cable. En la PC anfitriona, busca su dirección **IPv4** en los detalles de la conexión de red.
3. En la **otra PC**, abre `http://IP_DE_LA_PC_ANFITRIONA:8081/login`. Por ejemplo, si la IP de la anfitriona es `192.168.1.50`, abre `http://192.168.1.50:8081/login`.
4. Entra con una de las [cuentas de demostración](#cuentas-web-de-demostración). Mantén la PC anfitriona encendida y deja BoxPark en ejecución durante la demostración.

Si abre en la anfitriona pero la otra PC no se conecta, revisa que ambas estén en la misma red, que el firewall de la anfitriona permita el puerto **TCP 8081** en esa red privada y que BoxPark escuche en la red local. Si lo configuraste para escuchar solo en `127.0.0.1`, cambia `server.address` a `0.0.0.0` en la configuración local y reinicia. El acceso de los navegadores usa el puerto web **8081**. MySQL se queda en la anfitriona.

Para compartirlo **fuera de esa red**, hace falta una instancia desplegada en un servidor accesible desde internet. GitHub contiene el código fuente y el script SQL. Para esta entrega, la opción más sencilla es hacer la demostración en la misma red.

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

## Instalar el servidor

Haz estos pasos solo en la computadora que ejecutará BoxPark.

1. Instala **JDK 21** y **MySQL 8.4**. En GitHub, elige **Code → Download ZIP**, descomprime el proyecto y abre en Apache NetBeans la carpeta que contiene `pom.xml`. Si ya clonaste el repositorio, usa esa copia.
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

5. En NetBeans, ejecuta el objetivo Maven `spring-boot:run`. Cuando aparezca `Started BoxparkApplication` en **Output**, abre [localhost:8081/login](http://localhost:8081/login).

Si prefieres ejecutarlo sin NetBeans, usa **Maven Wrapper** desde la raíz del proyecto. Elige el comando de tu sistema:

| Sistema | Comando |
| --- | --- |
| Linux o macOS | `./mvnw spring-boot:run` |
| Windows (PowerShell) | `.\mvnw.cmd spring-boot:run` |

También puedes ejecutar el objetivo Maven `package` con el wrapper y arrancar el WAR desde la raíz con `java -jar target/boxpark-0.0.1-SNAPSHOT.war`. Si el puerto 8081 ya está ocupado, detén la instancia anterior de BoxPark antes de arrancar otra.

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
