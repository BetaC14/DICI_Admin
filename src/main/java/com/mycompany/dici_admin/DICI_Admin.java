/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.dici_admin;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.File;

public class DICI_Admin {

    public static void main(String[] args) {
        System.out.println("Iniciando DICI Admin...");
        
        // 1. Asegurar que las tablas existan
        ConexionBD.crearTablasIniciales();
        
        // 2. Probar el nuevo motor procesando un archivo físico de prueba
        // Cambia esta ruta por la de un archivo excel real en tu computadora
        File archivoTest = new File("/home/carlos/Descargas/nomina_abril.xlsx"); 
        
        if (archivoTest.exists()) {
            System.out.println("Procesando archivo: " + archivoTest.getName());
            String resultado = ProcesadorExcel.importarExcelABD(archivoTest);
            System.out.println("RESULTADO DEL MOTOR: " + resultado);
        } else {
            System.out.println("Nota: Coloca un archivo Excel real en la ruta del código para probar la inserción.");
        }
    }
}