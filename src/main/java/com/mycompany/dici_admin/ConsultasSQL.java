package com.mycompany.dici_admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase encargada de ejecutar las operaciones de inserción y consultas en SQLite.
 * @author carlos
 */
public class ConsultasSQL {

    /**
     * Registra un nuevo archivo Excel en la base de datos y devuelve su ID auto-generado.
     * @param nombre Nombre del archivo físico.
     * @param tipo Tipo de información ('Matrícula' o 'Nómina').
     * @param fecha Fecha en la que se realiza la carga.
     * @return int ID del archivo guardado, o -1 si ocurre un error.
     */
    public static int insertarArchivo(String nombre, String tipo, String fecha) {
        String sql = "INSERT INTO Tabla_Archivos(nombre_archivo, tipo_archivo, fecha_carga) VALUES(?,?,?);";
        
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, nombre);
            pstmt.setString(2, tipo);
            pstmt.setString(3, fecha);
            pstmt.executeUpdate();
            
            // Recuperamos el ID generado automáticamente por SQLite para usarlo como Clave Foránea
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar metadatos del archivo: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Inserta un registro individual de estudiante asociado a un archivo.
     */
    public static void insertarMatricula(String cedula, String nombre, int idArchivo) {
        String sql = "INSERT INTO Tabla_Matriculas(cedula, nombre, id_archivo) VALUES(?,?,?);";
        
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cedula);
            pstmt.setString(2, nombre);
            pstmt.setInt(3, idArchivo);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al insertar matrícula: " + e.getMessage());
        }
    }

    /**
     * Inserta un registro individual de personal asociado a un archivo.
     */
    public static void insertarNomina(String cedula, String nombre, String cargo, double sueldo, int idArchivo) {
        String sql = "INSERT INTO Tabla_Nominas(cedula, nombre, cargo, sueldo, id_archivo) VALUES(?,?,?,?,?);";
        
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cedula);
            pstmt.setString(2, nombre);
            pstmt.setString(3, cargo);
            pstmt.setDouble(4, sueldo);
            pstmt.setInt(5, idArchivo);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al insertar nómina: " + e.getMessage());
        }
    }
}