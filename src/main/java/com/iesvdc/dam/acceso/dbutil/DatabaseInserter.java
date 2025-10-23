package com.iesvdc.dam.acceso.dbutil;

import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.*;

import com.iesvdc.dam.acceso.modelo.*;

/**
 * Inserta los datos de un Excel en las tablas MySQL correspondientes.
 */
public class DatabaseInserter {

    /**
     * Inserta los datos del Excel en las tablas del modelo.
     * @param conexion Conexión a la base de datos
     * @param workbookModel Modelo del libro
     * @param excelPath Ruta del fichero Excel original
     */
    public static void insertDataFromExcel(Connection conexion, WorkbookModel workbookModel, String excelPath) {
        if (conexion == null || workbookModel == null) {
            System.err.println("Error de conexión o modelo workbook nulo.");
            return;
        }

        try (FileInputStream fis = new FileInputStream(new File(excelPath));
            Workbook excelWorkbook = WorkbookFactory.create(fis)) {

            for (int i = 0; i < excelWorkbook.getNumberOfSheets(); i++) {
                Sheet sheet = excelWorkbook.getSheetAt(i);
                TableModel tableModel = workbookModel.getTables().get(i);

                // Saltar si la hoja o el modelo de tabla es nulo
                if (tableModel == null || sheet == null) continue;

                System.out.println("Insertando datos en la tabla: " + tableModel.getName());

                // Construir SQL INSERT
                String insertSQL = buildInsertSQL(tableModel);
                try (PreparedStatement pstmt = conexion.prepareStatement(insertSQL)) {

                    // Recorrer filas empezando desde la segunda fila del Excel
                    Iterator<Row> rowIterator = sheet.iterator();

                    // Saltar la primeraa fila 
                    if (rowIterator.hasNext()) rowIterator.next();
                    
                    // Contador de filas insertadas
                    int rowCount = 0;

                    while (rowIterator.hasNext()) {
                        Row row = rowIterator.next();
                        fillPreparedStatement(pstmt, row, tableModel.getFields());
                        pstmt.executeUpdate();
                        rowCount++;
                    }

                    System.out.println("------------------------------------------------------------");
                    System.out.println(rowCount + " registros insertados en " + tableModel.getName() + ".\n");
                    System.out.println("------------------------------------------------------------");

                } catch (SQLException e) {
                    System.err.println("Error insertando datos en " + tableModel.getName() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Error general al procesar el Excel: " + e.getMessage());
        }
    }

    // Genera la sentencia SQL INSERT para una tabla.
    private static String buildInsertSQL(TableModel table) {
        StringBuilder sb = new StringBuilder("INSERT INTO ");
        sb.append(table.getName()).append(" (");

        List<FieldModel> fields = table.getFields();
        for (int i = 0; i < fields.size(); i++) {
            sb.append(fields.get(i).getName());
            if (i < fields.size() - 1) sb.append(", ");
        }

        sb.append(") VALUES (");
        for (int i = 0; i < fields.size(); i++) {
            sb.append("?");
            if (i < fields.size() - 1) sb.append(", ");
        }
        sb.append(")");

        return sb.toString();
    }

    // Obtiene el valor de una celda según su tipo.
    private static Object getCellValue(Cell cell, FieldType type) {
    try {
        switch (type) {
            case INTEGER:
                return (cell.getCellType() == CellType.NUMERIC)
                        ? (int) cell.getNumericCellValue()
                        : Integer.valueOf(cell.getStringCellValue().trim());
            case DECIMAL:
                return (cell.getCellType() == CellType.NUMERIC)
                        ? cell.getNumericCellValue()
                        : Double.valueOf(cell.getStringCellValue().trim());
            case BOOLEAN:
                return (cell.getCellType() == CellType.BOOLEAN)
                        ? cell.getBooleanCellValue()
                        : cell.getStringCellValue().trim().equalsIgnoreCase("true");
            case DATE:
                return (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell))
                        ? new java.sql.Date(cell.getDateCellValue().getTime())
                        : cell.getStringCellValue();
            case STRING:
            default:
                cell.setCellType(CellType.STRING);
                return cell.getStringCellValue().trim();
        }
    } catch (NumberFormatException e) {
        return null;
    }
}

    // Rellena el PreparedStatement con los valores de la fila.
    private static void fillPreparedStatement(PreparedStatement pstmt, Row row, List<FieldModel> fields) throws SQLException {
    for (int i = 0; i < fields.size(); i++) {
        Cell cell = row.getCell(i);
        Object value = (cell != null) ? getCellValue(cell, fields.get(i).getType()) : null;
        pstmt.setObject(i + 1, value);
    }
}

}
