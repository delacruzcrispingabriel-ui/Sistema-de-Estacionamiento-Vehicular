# BoxPark

Sistema universitario de gestión de estacionamiento con **24 plazas**. Permite registrar vehículos, asignar plazas, calcular cobros por tiempo, emitir boletas internas y marcar la asistencia del personal.

## Instalar BoxPark en otra PC

Esta guía usa **Windows** como ejemplo. MySQL y BoxPark se ejecutan en la misma computadora donde abrirás el sistema.

### 1. Descargar el proyecto y preparar los programas

1. En GitHub, pulsa **Code → Download ZIP** y extrae el archivo. Abre la carpeta extraída que contiene `pom.xml`, `src` y `database`.
2. Instala **JDK 21** y **MySQL Server 8.4**. Durante la instalación de MySQL, deja el puerto **3306** si está disponible y anota la clave que elijas para `root`.
3. Instala **MySQL Workbench** para importar el SQL. Workbench es el cliente gráfico. Comprueba que tu conexión apunta al servidor de esta PC en `127.0.0.1:3306`.
4. Si vas a trabajar desde **Apache NetBeans**, usa **File → Open Project…** y elige la carpeta que contiene `pom.xml`. Para ejecutarlo desde PowerShell, puedes omitir NetBeans.

En PowerShell, puedes comprobar Java con `java -version`. Si el comando falla o detecta otra versión, revisa que `JAVA_HOME` apunte a la carpeta del JDK y que su carpeta `bin` esté en el `PATH`. Abre una terminal nueva después de cambiar esas variables.

### 2. Crear la base de datos

1. Abre MySQL Workbench y conéctate con **`root`** o con una cuenta administradora de **esa PC**.
2. Abre [`database/boxpark.sql`](database/boxpark.sql) con **File → Open SQL Script** y pulsa **Run** sin seleccionar texto para ejecutar el archivo completo.
3. Comprueba que se creó la base y que hay datos de prueba. En una pestaña SQL nueva, ejecuta:

   ```sql
   SHOW TABLES FROM boxpark;
   SELECT COUNT(*) AS plazas FROM boxpark.spots;
   SELECT username, display_name FROM boxpark.employees ORDER BY username;
   ```

   Una instalación limpia debe mostrar siete tablas, **24 plazas** y ocho cuentas de demostración. El script puede ejecutarse otra vez sobre una base instalada con el mismo esquema. Los datos de demostración existentes se conservan. Los registros que hiciste en otra PC solo se trasladan si importas un respaldo de esa base.

### 3. Crear el usuario de MySQL para la aplicación

En una pestaña nueva de Workbench, todavía conectado como administrador, elige una clave propia. Sustituye el texto entre comillas y ejecuta:

```sql
CREATE USER 'boxpark_app'@'localhost'
IDENTIFIED BY 'REEMPLAZA_CON_TU_CLAVE';

GRANT SELECT, INSERT, UPDATE, DELETE
ON boxpark.* TO 'boxpark_app'@'localhost';
```

Si `boxpark_app` ya existe, conserva su contraseña y ejecuta solo el `GRANT`. Si olvidaste la clave y necesitas cambiarla, ejecuta `ALTER USER 'boxpark_app'@'localhost' IDENTIFIED BY 'TU_NUEVA_CLAVE';` con tu cuenta administradora.

La cuenta `root` se usa para preparar MySQL. La cuenta `boxpark_app` la usa el servidor de BoxPark. El usuario `admin` de la página es una cuenta distinta.

### 4. Guardar la conexión de BoxPark

En la raíz del proyecto, al lado de `pom.xml`, crea la carpeta `config` y guarda dentro el archivo `application.properties`. En Windows, verifica que el nombre termine en `.properties`.

```text
boxpark/
├── pom.xml
├── config/
│   └── application.properties
├── database/
│   └── boxpark.sql
└── src/
```

Pega estas líneas y sustituye `REEMPLAZA_CON_TU_CLAVE` por la misma contraseña de `boxpark_app`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/boxpark
spring.datasource.username=boxpark_app
spring.datasource.password=REEMPLAZA_CON_TU_CLAVE
spring.jpa.hibernate.ddl-auto=none
server.port=8081
```

Si MySQL usa otro puerto, modifica el `3306` de la URL. El puerto `8081` corresponde a BoxPark. Guarda tus credenciales en **`config/application.properties`**, que Git ignora. El archivo `src/main/resources/application.properties` contiene la configuración general del proyecto.

### 5. Iniciar y abrir BoxPark

Deja **MySQL Server** en ejecución. Puedes cerrar Workbench después de importar el SQL.

- **NetBeans.** Haz clic derecho en el proyecto → **Run Maven → Goals…**. Escribe `spring-boot:run` y pulsa **OK**.
- **Windows con PowerShell.** Abre la terminal en la carpeta donde está `pom.xml` y ejecuta:

  ```powershell
  .\mvnw.cmd spring-boot:run
  ```

- **Linux o macOS.** Desde la misma carpeta, ejecuta `bash ./mvnw spring-boot:run`.

Maven Wrapper descarga las dependencias la primera vez, así que ese arranque necesita internet. BoxPark usa Tomcat integrado. Cuando veas `HikariPool-1 - Added connection` y `Started BoxparkApplication`, abre **[http://localhost:8081/login](http://localhost:8081/login)** en esa PC. Deja la ejecución abierta mientras uses el sistema.

### Cuentas de demostración

| Usuario en BoxPark | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `BoxPark!2026` | Administrador |
| `operador` | `Operador!2026` | Operador |
| `lucia.paredes`, `mateo.salas`, `camila.torres`, `diego.ramirez`, `sofia.medina`, `andres.vega` | `Turno!2026` | Operador |

Para probar los módulos, inicia una jornada en **Asistencia**, asigna una plaza desde **Mapa y estadías** y localiza el vehículo en **Vehículos**. Registra su salida en **Cobros y boletas**, revisa el comprobante y finaliza la jornada. A S/ 1.00 por hora, una estadía de 90 minutos cuesta S/ 1.50.

### Si algo falla

| Mensaje | Qué revisar |
| --- | --- |
| `Unknown database 'boxpark'` | Importa el SQL en el mismo servidor y puerto que indica `spring.datasource.url`. |
| `Table 'boxpark.employees' doesn't exist` | Ejecuta el script completo y verifica con `SHOW TABLES FROM boxpark;`. |
| `Access denied for user 'boxpark_app'` | Revisa que la contraseña en `config/application.properties` coincida con MySQL. |
| `Communications link failure` | Comprueba que MySQL Server esté iniciado y que la URL tenga el puerto correcto. |
| `Port 8081 was already in use` | Detén la ejecución anterior de BoxPark o elige otro `server.port` y úsalo en el navegador. |
| `release version 21 not supported` | Usa JDK 21 en NetBeans y en la terminal. |
| El navegador dice que no se puede conectar | Espera a ver `Started BoxparkApplication` y revisa que la URL use el puerto configurado para BoxPark. |
