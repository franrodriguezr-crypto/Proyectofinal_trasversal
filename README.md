# TecnoRescate

Es un sistema que gestiona el servicio de recuperación digital.

**Descripción** 

Aplicación de escritorio que permite gestionar las órdenes de recuperación digital tales como 
de discos y dispositivos de memoria,además de administrar solicitantes y calcular el costo de cada servicio.

**Integrantes**

* Benjamin Diaz Fichelman
* Francisca Rodriguez Rivas

**Tecnologías utilizadas**

* Java 21
* JavaFX y Scene Builder
* Maven
* MySQL y JDBC
* IntelliJ IDEA
* Oracle SQL Developer Data Modeler
* Git y GitHub

**Funcionalidades de la app**

* Registro, Consulta, edición y eliminación de ordenes.
* Registro y selección de solicitantes.
* Cálculo de valor de recuperación segun lo rellenado en el formulario.
* Validación de datos.
* Búsqueda por código o nombre del solicitante.
* Persistencia de datos en base de datos (MySQL).


**Reglas de negocio**

* Máximo de 5 órdenes por solicitante.

**Configuración y ejecución**

1.- Abrir el proyecto en IntelliJ IDEA con java 21.
2.- Cargar las dependencias de Maven.
3.- Ejecuta database/creacion_bd.sql en MySQL sobre una instalación nueva de la base de datos 
(ejecutar desde un usuario root).
4.- Ejecuta database/crear_usuario_app.sql, reemplaza la contraseña de ejemplo por la contraseña local. 
5.- Ingresar a Run → Edit Configurations y crear una configuración Maven con los siguientes parámetros:
Name: TecnoRescate
Run: javafx:run
JRE: Java 21
Environment variables: DB_PASSWORD=contraseña_local
6.- Presiona Apply y luego Run.