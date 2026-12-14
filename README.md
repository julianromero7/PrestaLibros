# PrestaLibros
sistema para una biblioteca escolar. examen transversal

## Que se uso
Java 21, JavaFX, Maven, MySQL y JDBC.

## Como ejecutarlo
Crear la base de datos ejecutando el script demo/prestalibros.sql en MySQL Workbench.
Cambiar el usuario y la clave en demo/src/main/java/com/example/demo/dao/ConexionBD.java.
Abrir la carpeta demo en IntelliJ y ejecutar la clase Launcher

## Funciones
Agregar, editar, eliminar y buscar material con filtro en tiempo real.
Prestar y devolver material a un socio
Calculo de multa por atraso, distinto según el tipo de material

## Arquitectura
Modelo: Material (abstracta) con Libro, Revista y Dvd, interfaz Prestable, Socio y Prestamo
Vista: archivos FXML
Controlador: MaterialController y FormularioController
Persistencia: patron DAO/Repository sobre MySQL con sentencias parametrizadas.

## Base de datos
El diagrama entidad-relación está en MER_prestalibros.png.
