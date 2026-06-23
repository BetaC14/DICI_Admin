package com.mycompany.dici_admin;

import javax.swing.JTable;
import java.awt.Font;
import java.awt.font.FontRenderContext;

/**
 * Utilidades cosméticas y de comportamiento para la interfaz gráfica.
 * @author Carlos Bermúdez
 */
public class DisenoUI {

    /**
     * Ajusta automáticamente el ancho de las columnas de una JTable 
     * según el tamaño real de su contenido más largo y su cabecera.
     * Evita tener que redimensionar las celdas manualmente.
     * @param tabla La JTable que se desea redimensionar.
     */
    public static void ajustarColumnasAlContenido(JTable tabla) {
        // Desactivar el redimensionado automático restrictivo de Swing
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Font fuente = tabla.getFont();
        Font fuenteCabecera = tabla.getTableHeader().getFont();
        if (fuenteCabecera == null) fuenteCabecera = fuente;

        // Recorrer cada columna de la tabla para calcular su tamaño ideal
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            int anchoMaximo = 0;

            // 1. Medir el texto del título (Cabecera)
            String textoCabecera = tabla.getColumnName(col);
            int anchoCabecera = (int) fuenteCabecera.getStringBounds(textoCabecera, frc).getWidth();
            if (anchoCabecera > anchoMaximo) {
                anchoMaximo = anchoCabecera;
            }

            // 2. Recorrer las filas buscando el registro más largo
            for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                Object valorCelda = tabla.getValueAt(fila, col);
                if (valorCelda != null) {
                    String textoCelda = valorCelda.toString();
                    int anchoCelda = (int) fuente.getStringBounds(textoCelda, frc).getWidth();
                    if (anchoCelda > anchoMaximo) {
                        anchoMaximo = anchoCelda;
                    }
                }
            }

            // 3. Aplicar el ancho calculado + un margen de respiro de 20 píxeles
            int padding = 20;
            tabla.getColumnModel().getColumn(col).setPreferredWidth(anchoMaximo + padding);
        }
    }
}