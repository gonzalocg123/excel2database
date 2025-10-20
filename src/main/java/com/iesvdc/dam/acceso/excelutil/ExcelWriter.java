package com.iesvdc.dam.acceso.excelutil;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.iesvdc.dam.acceso.conexion.Config;

public class ExcelWriter {

    /**
     * Exporta todas las tablas de la base de datos a un archivo Excel (.xlsx)
     * Cada hoja del libro representa una tabla.
     *
     * @param conn conexión abierta a la base de datos
     * @param outputPath ruta del fichero Excel de salida
     */
    public static void exportToExcel(Connection conn, String outputPath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            DatabaseMetaData meta = conn.getMetaData();

            // obtenemos todas las tablas del esquema actual
            Properties props = Config.getProperties("config.properties");
            String dbName = props.getProperty("database");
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

                    // Autoajuste de columnas
                    for (int i = 0; i < columnCount; i++) {
                        sheet.autoSizeColumn(i);
                    }

                } catch (SQLException e) {
                    System.err.println("Error exportando tabla " + tableName + ": " + e.getMessage());
                }
            }

            // Guardamos el fichero
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                workbook.write(fos);
            }

            System.out.println("Exportación completada. Archivo generado en: " + outputPath);

        } catch (SQLException | IOException e) {
            System.err.println("Error general en la exportación: " + e.getMessage());
        }
    }
}
