package com.mycompany.dici_admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


/**
 * Clase encargada de la persistencia y conexión local con SQLite.
 *
 * @author carlos
 */
public class ConexionBD {

    // Configuración de la URL de conexión local
    // Al usar esta ruta, el archivo 'dici_admin.db' se creará en la raíz del proyecto
    private static final String URL = "jdbc:sqlite:dici_admin.db";
    private static Connection conectar = null;

    /**
     * Obtiene la conexión activa a la base de datos. Si no existe el archivo
     * .db, SQLite lo crea automáticamente.
     *
     * @return Connection objeto de conexión listo para usar.
     */
    public static Connection obtenerConexion() {
        try {
            // Si la conexión ya existe y está abierta, la reutilizamos (Singleton simple)
            if (conectar != null && !conectar.isClosed()) {
                return conectar;
            }

            // Registramos el driver de SQLite (ya lo añadimos en el pom.xml)
            Class.forName("org.sqlite.JDBC");

            // Establecemos la conexión
            conectar = DriverManager.getConnection(URL);
            System.out.println("Conexión exitosa a SQLite: " + URL);

        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver de SQLite. " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }

        return conectar;
    }
    /**
     * Crea las tablas iniciales del sistema si no existen en el archivo SQLite.
     */
    public static void crearTablasIniciales() {
        // 1. Definimos las sentencias SQL (DDL) para cada tabla
        String tablaArchivos = "CREATE TABLE IF NOT EXISTS Tabla_Archivos ("
                + "id_archivo INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre_archivo TEXT NOT NULL, "
                + "tipo_archivo TEXT NOT NULL, " // 'Matrícula' o 'Nómina'
                + "fecha_carga TEXT NOT NULL"
                + ");";

        String tablaMatriculas = "CREATE TABLE IF NOT EXISTS Tabla_Matriculas ("
                + "id_matricula INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "cedula TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "id_archivo INTEGER, "
                + "FOREIGN KEY (id_archivo) REFERENCES Tabla_Archivos(id_archivo) ON DELETE CASCADE"
                + ");";

        String tablaNominas = "CREATE TABLE IF NOT EXISTS Tabla_Nominas ("
                + "id_nomina INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "cedula TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "cargo TEXT, "
                + "sueldo REAL, "
                + "id_archivo INTEGER, "
                + "FOREIGN KEY (id_archivo) REFERENCES Tabla_Archivos(id_archivo) ON DELETE CASCADE"
                + ");";

        // 2. Ejecutamos las consultas usando la conexión activa
        try (Connection conn = obtenerConexion(); java.sql.Statement stmt = conn.createStatement()) {

            // Habilitamos el soporte para claves foráneas en SQLite (por defecto viene apagado)
            stmt.execute("PRAGMA foreign_keys = ON;");

            // Creamos cada tabla en orden
            stmt.execute(tablaArchivos);
            stmt.execute(tablaMatriculas);
            stmt.execute(tablaNominas);

            System.out.println("Tablas de la base de datos verificadas/creadas con éxito.");

        } catch (SQLException e) {
            System.err.println("Error al inicializar las tablas de la BD: " + e.getMessage());
        }
    }

    /**
     * Cierra la conexión de manera segura cuando la app termine.
     */
    public static void cerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) {
                conectar.close();
                System.out.println("Conexión a SQLite cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la base de datos: " + e.getMessage());
        }
    }
}