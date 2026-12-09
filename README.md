# TextilSur
### Sistema de gestión de solicitudes de personalización textil

## 1. Funcionalidades principales

### Gestión de clientes
- Registrar clientes.
- Asociar clientes a solicitudes.
- Validar los datos obligatorios del cliente.
- Utilizar un código único para identificar cada cliente.

### Gestión de solicitudes
- Registrar solicitudes de Bordado y Estampado.
- Consultar solicitudes mediante una tabla.
- Buscar solicitudes.
- Editar solicitudes existentes.
- Eliminar solicitudes con confirmación.
- Actualizar el estado de las solicitudes.

### Cálculo de valores

El sistema calcula automáticamente el costo de cada solicitud según su tipo de personalización.

**Bordado:**
- Hilo normal: $50 por centena de puntadas.
- Hilo especial: $150 por centena de puntadas.

Fórmula:

`Cantidad de prendas × Puntadas en centenas × Tarifa del hilo`

**Estampado:**
- Tamaño pequeño: $2.000.
- Tamaño grande: $3.500.
- Acabado mate: $0 adicional.
- Acabado brillante: $500 adicional.

Fórmula:

`Cantidad de prendas × (Tarifa por tamaño + Recargo por acabado)`

### Resumen de solicitudes

La interfaz muestra:
- Cantidad total de solicitudes registradas.
- Suma de los valores de las solicitudes.

### Reglas de negocio

- Los códigos de solicitud utilizan el formato TEX-0000.
- Los códigos de clientes utilizan el formato ENT-0000.
- La cantidad de prendas debe estar entre 1 y 100.
- Las puntadas de Bordado deben estar entre 1 y 500.
- Los estados disponibles son Pendiente, En proceso y Finalizada.
- Variante R3: máximo 10 solicitudes activas de Bordado y 8 de Estampado. Las solicitudes Finalizadas no se consideran activas.



## 2. Instalación y configuración

### Paso 1. Descargar el proyecto

Clonar el repositorio desde GitHub o descargar el proyecto en formato ZIP.

Abrir la carpeta del proyecto desde IntelliJ IDEA.

### Paso 2. Crear la base de datos

1. Abrir MySQL Workbench.
2. Conectarse al servidor MySQL local.
3. Abrir el archivo ubicado en:

`sql/textilsur_db.sql`

4. Ejecutar el script SQL completo.

Este script crea la base de datos `textilsur_db`, sus tablas, relaciones y algunos registros ficticios de prueba.

### Paso 3. Configurar la conexión JDBC

Abrir el siguiente archivo:

`src/main/java/cl/duoc/textilsur/database/ConexionMySQL.java`

Verificar los parámetros de conexión:

- URL: `jdbc:mysql://localhost:3306/textilsur_db`
- Usuario: `root`
- Contraseña: `admin`

**Importante:** La contraseña indicada corresponde a la configuración actual del proyecto. Debe reemplazarse por la contraseña configurada en el servidor MySQL local.

### Paso 4. Descargar las dependencias

Al abrir el proyecto, IntelliJ IDEA reconocerá el archivo `pom.xml`.

Sincronizar Maven para descargar las dependencias necesarias, incluyendo JavaFX y MySQL Connector/J.

### Paso 5. Ejecutar la aplicación

Localizar la clase:

`src/main/java/cl/duoc/textilsur/Launcher.java`

Ejecutar el método `main()` para iniciar la aplicación.

También es posible ejecutar desde una terminal ubicada en la raíz del proyecto:

```bash
mvn clean javafx:run
```

## 3. Manual de uso

### Registrar una solicitud

1. Ingresar un código de solicitud con formato TEX-0000.
2. Escribir la descripción del trabajo.
3. Indicar la cantidad de prendas.
4. Ingresar el código del cliente existente.
5. Seleccionar el estado.
6. Seleccionar el tipo de personalización.
7. Completar los campos específicos del tipo seleccionado.
8. Presionar el botón **Registrar orden**.

### Consultar solicitudes

Las solicitudes registradas se muestran en la tabla principal.

La tabla permite visualizar el código, tipo de trabajo, cliente, estado y valor calculado.

### Buscar solicitudes

Utilizar el campo de búsqueda para localizar solicitudes según los criterios habilitados en la aplicación.

### Editar una solicitud

1. Seleccionar una fila de la tabla.
2. Los datos de la solicitud se cargarán en el formulario.
3. Modificar los campos permitidos.
4. Presionar **Guardar cambios**.

### Eliminar una solicitud

1. Seleccionar la solicitud en la tabla.
2. Presionar **Eliminar seleccionada**.
3. Confirmar la eliminación.

### Limpiar formulario

Presionar **Limpiar formulario** para dejar los campos disponibles para un nuevo registro.

### Recargar información

Presionar **Recargar** para volver a consultar los registros almacenados en la base de datos.


## 4. Base de datos

La aplicación utiliza MySQL para almacenar la información.

Las principales tablas son:

- **cliente:** Almacena los datos de los clientes.
- **orden_textil:** Almacena los datos generales de cada solicitud.
- **orden_bordado:** Almacena los atributos específicos de las solicitudes de Bordado.
- **orden_estampado:** Almacena los atributos específicos de las solicitudes de Estampado.

Las tablas se relacionan mediante claves primarias y foráneas para mantener la integridad de los datos.

Las operaciones de persistencia utilizan JDBC y consultas SQL parametrizadas mediante `PreparedStatement`.

## 5. Persistencia de datos

La información se almacena directamente en MySQL.

Esto permite conservar los registros después de cerrar la aplicación y recuperarlos cuando se inicia nuevamente.

Las operaciones principales de persistencia son:

- INSERT: Registrar información.
- SELECT: Consultar información.
- UPDATE: Modificar información.
- DELETE: Eliminar información.

## 6. Autores

**Proyecto:** TextilSur – Sistema de gestión de solicitudes de personalización textil.

**Asignatura:** Programación Orientada a Objetos (DSY1102).

**Evaluación:** Evaluación Final Transversal.

**Integrantes:**  
- Integrante 1: Vicente Fuentealba
- Integrante 2: Eduardo Silva

**Institución:** DUOC UC.

---

*TextilSur – Sistema de gestión de solicitudes de personalización textil.*
