# BoxPark

BoxPark es un proyecto universitario de gestión de estacionamiento vehicular. Su objetivo es que el operador pueda registrar entradas y salidas, localizar vehículos, cobrar por el tiempo de estadía y registrar su jornada de trabajo.

## Estado del proyecto

La primera versión es una maqueta interactiva en HTML con datos ficticios. La aplicación con Spring Boot y MySQL está planificada.

## Módulos

| Módulo | Funciones previstas |
| --- | --- |
| Mapa y estadías | Registrar entradas y salidas, generar un código por visita y asignar una plaza compatible. El croquis final tendrá al menos 20 plazas identificadas por fila y número, como A-03. |
| Vehículos | Agregar, buscar, editar y desactivar registros. Guardar placa, categoría, marca, modelo y color. |
| Tarifario | Configurar la tarifa por tipo de vehículo. La tarifa inicial de referencia es S/ 1.00 por hora. |
| Cobros y boletas | Calcular el importe proporcional al tiempo, registrar el pago y generar una boleta interna de demostración. |
| Empleados y asistencia | Gestionar el acceso del personal y registrar el inicio y el fin de cada jornada. |
| Panel e historial | Consultar ingresos, ocupación, vehículos con mayor permanencia y movimientos anteriores. |

## Cómo probar la maqueta

1. Cuando el archivo esté en el repositorio, descarga `docs/maqueta/BoxPark.html`.
2. Ábrelo en un navegador y pulsa **Ingresar a BoxPark**. Los datos de acceso ya están rellenados.
3. Selecciona una plaza ocupada, registra un cobro y abre la boleta desde **Cobros y boletas**.

La maqueta se ejecuta en el navegador. Los cambios de demostración se reinician al recargarla.

## Ejemplo de cobro

Si una miniván ingresa a las 10:15 y sale a las 11:45, su estadía dura 90 minutos. Con una tarifa de S/ 1.00 por hora, el importe es **S/ 1.50**. Al confirmar el pago, la estadía se cierra, la plaza queda libre y se genera la boleta interna.

## Tecnologías previstas

Java, Spring Boot, Spring MVC, Spring Data JPA, JSP, HTML, CSS, JavaScript, MySQL y Maven. El proyecto se abrirá en Apache NetBeans y se empaquetará como WAR ejecutable con Tomcat integrado.

## Estructura prevista

```text
boxpark/
├── README.md
├── .gitignore
├── pom.xml
├── src/
├── database/
│   └── boxpark.sql
└── docs/
    ├── maqueta/
    │   └── BoxPark.html
    └── capturas/
```

## Instalación de la aplicación

Cuando esté disponible la versión Spring Boot, se necesitará un JDK compatible con el proyecto y un servidor MySQL. La instalación consistirá en importar `database/boxpark.sql`, configurar `DB_URL`, `DB_USER` y `DB_PASSWORD` en el entorno, y ejecutar el WAR generado por Maven. El script SQL de entrega incluirá únicamente datos ficticios.

## Integrantes

Completar con los nombres del equipo, el curso y las responsabilidades.
