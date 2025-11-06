package com.iesvdc.dam.acceso.excelutil;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Clase responsable de exportar el contenido de una base de datos MySQL a un archivo Excel (.xlsx).
 * <p>
 * Cada tabla de la base de datos se representa como una hoja en el libro Excel.
 * Las columnas se corresponden con los campos de la tabla, y cada fila con un registro.
 * </p>
 *
 * @see java.sql.Connection
 * @see java.sql.DatabaseMetaData
 * @see org.apache.poi.ss.usermodel.Workbook
 */
public class ExcelWriter {

    /**
     * Exporta todas las tablas de una base de datos a un archivo Excel.
     *
     * @param conn      conexión activa a la base de datos
     * @param outputPath ruta del archivo Excel de salida (.xlsx)
     * @param dbName    nombre de la base de datos a exportar
     */
    public static void exportToExcel(Connection conn, String outputPath, String dbName) {
        try (Workbook workbook = new XSSFWorkbook()) {
            DatabaseMetaData meta = conn.getMetaData();

            ResultSet tables = meta.getTables(dbName, null, "%", new String[]{"TABLE"});

            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("Exportando tabla: " + tableName);

                Sheet sheet = workbook.createSheet(tableName);

                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName)) {

                    ResultSetMetaData rsMeta = rs.getMetaData();
                    int columnCount = rsMeta.getColumnCount();

                    // Escribimos encabezados
                    Row headerRow = sheet.createRow(0);
                    for (int i = 1; i <= columnCount; i++) {
                        Cell cell = headerRow.createCell(i - 1);
                        cell.setCellValue(rsMeta.getColumnName(i));
                    }

                    // Escribimos los datos
                    int rowNum = 1;
                    while (rs.next()) {
                        Row row = sheet.createRow(rowNum++);
                        for (int i = 1; i <= columnCount; i++) {
                            Object value = rs.getObject(i);
                            Cell cell = row.createCell(i - 1);
                            if (value != null) {
                                cell.setCellValue(value.toString());
                            }
                        }
                    }

                } catch (SQLException e) {
                    System.err.println("Error exportando tabla " + tableName + ": " + e.getMessage());
                }
            }

            // Guardamos el fichero
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                workbook.write(fos);
            }

            System.out.println("------------------------------------------------------------");
            System.out.println("Exportación completada. Archivo generado en: " + outputPath);
            System.out.println("------------------------------------------------------------");

        } catch (SQLException | IOException e) {
            System.err.println("Error general en la exportación: " + e.getMessage());
        }
    }
}
