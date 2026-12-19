# Librería El Marcapáginas

Proyecto de evaluación continua de Acceso a Datos.

**Autor:** Rafael Monge Pampara  
**Curso:** 2.º DAM

## 1. Descripción

Aplicación de escritorio para gestionar los socios y los libros de una librería. El proyecto utiliza JPA e Hibernate para realizar operaciones sobre una base de datos PostgreSQL.

Se ha utilizado el proyecto base proporcionado por el profesor, completando la capa de persistencia y acceso a datos.

## 2. Tecnologías utilizadas

- Java 21 
- IntelliJ IDEA
- PostgreSQL
- pgAdmin 4

## 3. Configuración de la base de datos

Ejecutar los scripts de la carpeta `sql` siguiendo este orden:

1. `00_crear_base_datos.sql`: crear el usuario y la base de datos. Ejecutar las dos sentencias por separado.
2. `01_crear_esquema.sql`: crear las tablas socio y libro.
3. `02_datos.sql`: insertar los datos iniciales.
4. `03_comprobar.sql`: comprobar los registros.

Los scripts de creación y carga deben ejecutarse una sola vez sobre una instalación nueva.

Datos de conexión:

- Servidor: localhost
- Puerto: 5432
- Base de datos: libreria_marcapaginas
- Usuario: libreria_app

La contraseña debe configurarse previamente y no se incluye en el repositorio.

## 4. Compilación y ejecución

1. Abrir el proyecto en IntelliJ IDEA mediante el archivo `pom.xml`.
2. Seleccionar JDK 21 o superior.
3. Cargar las dependencias de Maven.
4. Configurar la variable de entorno `LIBRERIA_DB_PASSWORD` en Run > Edit Configurations.
5. Ejecutar `MainORM.java`.

Para comprobar la conexión se puede ejecutar `PruebaConexionORM.java`.

Para comprobar las transacciones se puede ejecutar `PruebaTransaccionesORM.java`.

Las tres configuraciones de ejecución necesitan la variable de entorno indicada.

Hibernate valida el esquema de la base de datos sin crearlo automáticamente.

## 5. Ejercicios realizados

### 1. Mapeo de entidades

Se han configurado las entidades SocioEntidad y LibroEntidad mediante anotaciones JPA y se han registrado en persistence.xml.

### 2. Conexión ORM

JpaUtil gestiona la creación de EntityManagerFactory y la obtención de EntityManager. La contraseña se recupera mediante una variable de entorno.

### 3. Transacciones

TransaccionesORM permite reutilizar la gestión de transacciones, realizando commit cuando una operación finaliza correctamente y rollback cuando se produce un error.

### 4. DAO de socios

Implementación de las operaciones de listado, búsqueda, inserción, actualización y eliminación de socios.

### 5. DAO de libros

Implementación de las operaciones de listado, búsqueda, inserción, actualización y eliminación de libros.

### 6. Consultas JPQL

Filtro de socios por nombre sin distinguir mayúsculas y minúsculas y filtro de libros con stock inferior al límite indicado.

Las consultas utilizan parámetros.

### 7. Traspaso de stock

Permite trasladar unidades entre dos libros mediante una única transacción, comprobando la existencia de los libros, los identificadores, la cantidad y el stock disponible.

### 8. Pruebas de transacciones

Se ha creado PruebaTransaccionesORM para verificar el commit, el rollback real mediante flush, el rechazo de correos duplicados y el control de stock insuficiente.

## 6. Pruebas realizadas

- Conexión correcta con PostgreSQL.
- Listado inicial de tres socios y cinco libros.
- Alta, actualización y eliminación de socios.
- Alta, actualización y eliminación de libros.
- Búsqueda por ID existente e inexistente.
- Filtro de socios con el texto ANA.
- Filtro de libros con stock inferior a 10.
- Rechazo de correos duplicados.
- Traspaso correcto de dos unidades de stock.
- Rechazo de traspasos con stock insuficiente.
- Rollback real después de ejecutar flush.
- Persistencia de los datos al cerrar y volver a abrir la aplicación.

Todas las pruebas realizadas han finalizado correctamente.

La prueba de commit modifica el stock de la base de datos, por lo que su ejecución repetida cambia las cantidades disponibles.

## 7. Conclusión

Esta práctica me ha permitido aprender a conectar una aplicación Java con PostgreSQL mediante JPA e Hibernate, utilizar el patrón DAO y realizar operaciones CRUD.

También he podido comprender la importancia de las transacciones para mantener la integridad de los datos cuando se producen errores.