package com.iesvdc.dam.acceso.excelutil;

import com.iesvdc.dam.acceso.modelo.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Clase que analiza un fichero Excel (.xlsx) y construye un modelo de datos en memoria.
 * Cada hoja del libro representa una tabla con su estructura y datos.
 * 
 * La primera fila define los nombres de las columnas.
 * Las filas siguientes contienen los datos.
 */
public class ExcelReader {
    /**
     * Lee un archivo Excel y genera un modelo estructurado en memoria.
     *
     * @param filePath ruta completa del archivo Excel (.xlsx)
     * @return un objeto {@link WorkbookModel} que contiene las tablas y sus campos detectados
     */
    public static WorkbookModel readExcel(String filePath) {
        List<TableModel> tables = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
            Workbook workbook = new XSSFWorkbook(fis)) {

            for (Sheet sheet : workbook) {
                String tableName = sheet.getSheetName();
                TableModel table = new TableModel(tableName);

                // Leer la primera fila para obtener los nombres de las columnas
                Row headerRow = sheet.getRow(0);
                if (headerRow == null) continue;

                int columnCount = headerRow.getPhysicalNumberOfCells();

                // Analizar las celdas de datos para conseguir tipos de datos
                Map<Integer, FieldType> detectedTypes = new HashMap<>();

                for (int c = 0; c < columnCount; c++) {
                    detectedTypes.put(c, FieldType.UNKNOWN);
                }

                // Deducir tipos de datos recorriendo las filas de datos
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;

                    for (int c = 0; c < columnCount; c++) {
                        Cell cell = row.getCell(c);
                        if (cell == null) continue;

                        FieldType current = detectedTypes.get(c);
                        FieldType inferred = inferType(cell);

                        // Si ya tenemos un tipo más general (STRING), no lo cambiamos
                        if (current == FieldType.UNKNOWN || 
                            (current != FieldType.STRING && inferred == FieldType.STRING)) {
                            detectedTypes.put(c, inferred);
                        }
                    }
                }

                // Crear los FieldModel a partir de las cabeceras y tipos detectados
                for (int c = 0; c < columnCount; c++) {
                    String columnName = headerRow.getCell(c).getStringCellValue();
                    FieldType type = detectedTypes.getOrDefault(c, FieldType.STRING);
                    table.addField(new FieldModel(columnName, type));
                }

                tables.add(table);
            }

        } catch (IOException e) {
            System.err.println("Error al leer el fichero Excel: " + e.getMessage());
        }

        return new WorkbookModel(tables);
    }

    /**
     * Detecta el tipo de dato más adecuado para una celda determinada.
     *
     * @param cell celda del archivo Excel
     * @return tipo de campo detectado según el contenido de la celda
     * @see FieldType
     */
    private static FieldType inferType(Cell cell) {
        switch (cell.getCellType()) {
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    return FieldType.DATE;
                }
                double val = cell.getNumericCellValue();
                return (val == Math.floor(val)) ? FieldType.INTEGER : FieldType.DECIMAL;
            }
            case BOOLEAN -> {
                return FieldType.BOOLEAN;
            }
            case STRING -> {
                String s = cell.getStringCellValue().trim().toLowerCase();
                if (s.equals("true") || s.equals("false")) return FieldType.BOOLEAN;
                try {
                    Double.valueOf(s);
                    return s.contains(".") ? FieldType.DECIMAL : FieldType.INTEGER;
                } catch (NumberFormatException e) {
                    // No es un número
                }
                return FieldType.STRING;
            }
            default -> {
                return FieldType.STRING;
            }
        }
    }
}
