package com.mycompany.dici_admin;

import java.io.File;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import org.apache.poi.ss.usermodel.*;

/**
 * Motor de Tolerancia Absoluta para Formatos de la Misión Ribas.
 * Copia la lógica de lectura abierta de Ana pero mapeando dinámicamente a SQLite.
 * @author Carlos Bermúdez
 */
public class ProcesadorExcel {

    public static String importarExcelABD(File archivo) {
        String mensaje = "Error en el procesamiento del archivo.";
        
        try (FileInputStream fis = new FileInputStream(archivo);
             Workbook book = WorkbookFactory.create(fis)) {
            
            Sheet hoja = book.getSheetAt(0);
            Iterator<Row> filaIterator = hoja.rowIterator();
            
            int idxCedula = -1;
            int idxNombre = -1;
            int idxApellido = -1;
            int idxCargo = -1;
            int idxSueldo = -1;
            
            String tipoArchivo = "Matrícula"; // Por defecto para Misión Ribas
            int idArchivoGen = -1;
            int filasProcesadas = 0;
            
            // Recorremos absolutamente todas las filas, igual que el DICI original
            while (filaIterator.hasNext()) {
                Row fila = filaIterator.next();
                if (fila == null) continue;
                
                // 1. ESCANEO DE CABECERA: Si encontramos las palabras clave en cualquier fila, asignamos los índices
                boolean esCabecera = false;
                for (int c = 0; c < fila.getLastCellNum(); c++) {
                    String texto = getValorCeldaString(fila.getCell(c)).toLowerCase().trim();
                    if (texto.contains("cedula") || texto.contains("identidad") || texto.contains("c.i")) {
                        idxCedula = c;
                        esCabecera = true;
                    }
                    if (texto.contains("nombre")) {
                        idxNombre = c;
                        esCabecera = true;
                    }
                    if (texto.contains("apellido")) {
                        idxApellido = c;
                    }
                    if (texto.contains("cargo")) {
                        idxCargo = c;
                        tipoArchivo = "Nómina";
                    }
                    if (texto.contains("sueldo") || texto.contains("salario")) {
                        idxSueldo = c;
                        tipoArchivo = "Nómina";
                    }
                }
                
                // Si es la fila que contiene los títulos de las columnas, saltamos a la siguiente fila de datos
                if (esCabecera && idArchivoGen == -1) {
                    String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
                    idArchivoGen = ConsultasSQL.insertarArchivo(archivo.getName(), tipoArchivo, fechaActual);
                    continue; 
                }
                
                // 2. EXTRACCIÓN DE DATOS: Si ya encontramos la cabecera en alguna fila previa, extraemos
                if (idArchivoGen != -1 && idxCedula != -1) {
                    String cedulaRaw = getValorCeldaString(fila.getCell(idxCedula)).replaceAll("[^\\d]", "").trim();
                    
                    // Si no hay números en la cédula (filas vacías, notas, firmas), la ignoramos pacíficamente
                    if (cedulaRaw.isEmpty() || cedulaRaw.length() < 5) {
                        continue;
                    }
                    
                    String nombreRaw = (idxNombre != -1) ? getValorCeldaString(fila.getCell(idxNombre)) : "";
                    String apellidoRaw = (idxApellido != -1) ? getValorCeldaString(fila.getCell(idxApellido)) : "";
                    
                    // Unificar nombres y apellidos de forma limpia
                    String nombreCompleto = (apellidoRaw + " " + nombreRaw).trim().toUpperCase();
                    if (nombreCompleto.isEmpty()) nombreCompleto = "REGISTRO SIN NOMBRE";
                    
                    // Guardar en la base de datos
                    if (tipoArchivo.equals("Matrícula")) {
                        ConsultasSQL.insertarMatricula(cedulaRaw, nombreCompleto, idArchivoGen);
                    } else {
                        String cargoRaw = (idxCargo != -1) ? getValorCeldaString(fila.getCell(idxCargo)) : "SIN CARGO";
                        double sueldoRaw = 0.0;
                        if (idxSueldo != -1) {
                            try {
                                sueldoRaw = fila.getCell(idxSueldo).getNumericCellValue();
                            } catch (Exception e) {
                                sueldoRaw = 0.0;
                            }
                        }
                        ConsultasSQL.insertarNomina(cedulaRaw, nombreCompleto, cargoRaw, sueldoRaw, idArchivoGen);
                    }
                    filasProcesadas++;
                }
            }
            
            if (idArchivoGen == -1) {
                return "Error: No se pudo mapear el formato de columnas de este Excel.";
            }
            
            mensaje = "¡Importación Dinámica Exitosa! Tipo detectado: [" + tipoArchivo + "]. Se guardaron " + filasProcesadas + " registros.";
            
        } catch (Exception e) {
            mensaje = "Error en el procesamiento del Excel: " + e.getMessage();
            e.printStackTrace();
        }
        
        return mensaje;
    }

    private static String getValorCeldaString(Cell celda) {
        if (celda == null) return "";
        try {
            switch (celda.getCellType()) {
                case STRING: return celda.getStringCellValue().trim();
                case NUMERIC: return String.format("%.0f", celda.getNumericCellValue()).trim();
                case BOOLEAN: return String.valueOf(celda.getBooleanCellValue());
                case FORMULA:
                    try { return celda.getStringCellValue().trim(); } 
                    catch (Exception e) { return String.format("%.0f", celda.getNumericCellValue()).trim(); }
                default: return "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}