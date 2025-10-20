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
     * @param conexion Conexión activa a la base de datos
     * @param workbookModel Modelo del libro (tablas y campos)
     * @param excelPath Ruta del fichero Excel original
     */
    public static void insertDataFromExcel(Connection conexion, WorkbookModel workbookModel, String excelPath) {
        if (conexion == null || workbookModel == null) {
            System.err.println("Error: conexión o modelo nulos.");
            return;
        }

        try (FileInputStream fis = new FileInputStream(new File(excelPath));
            Workbook excelWorkbook = WorkbookFactory.create(fis)) {

            for (int i = 0; i < excelWorkbook.getNumberOfSheets(); i++) {
                Sheet sheet = excelWorkbook.getSheetAt(i);
                TableModel tableModel = workbookModel.getTables().get(i);

                if (sheet == null) continue;

                System.out.println("Insertando datos en la tabla: " + tableModel.getName());

                // Construir SQL INSERT
                String insertSQL = buildInsertSQL(tableModel);
                try (PreparedStatement pstmt = conexion.prepareStatement(insertSQL)) {

                    // Recorrer filas (empezando en la 2ª, índice 1)
                    Iterator<Row> rowIterator = sheet.iterator();
                    if (rowIterator.hasNext()) rowIterator.next(); // Saltar encabezados

                    int rowCount = 0;
                    while (rowIterator.hasNext()) {
                        Row row = rowIterator.next();
                        fillPreparedStatement(pstmt, row, tableModel.getFields());
                        pstmt.executeUpdate();
                        rowCount++;
                    }

                    System.out.println(rowCount + " registros insertados en " + tableModel.getName() + ".\n");

                } catch (SQLException e) {
                    System.err.println("Error insertando datos en " + tableModel.getName() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Error general al procesar el Excel: " + e.getMessage());
        }
    }

    // ---------------------- MÉTODOS AUXILIARES ----------------------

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

    private static void fillPreparedStatement(PreparedStatement pstmt, Row row, List<FieldModel> fields) throws SQLException {
        for (int i = 0; i < fields.size(); i++) {
            FieldModel field = fields.get(i);
            Cell cell = row.getCell(i);

            if (cell == null) {
                pstmt.setObject(i + 1, null);
                continue;
            }

            try {
                switch (field.getType()) {
                    case INTEGER:
                        if (cell.getCellType() == CellType.NUMERIC) {
                            pstmt.setInt(i + 1, (int) cell.getNumericCellValue());
                        } else {
                            pstmt.setInt(i + 1, Integer.parseInt(cell.getStringCellValue().trim()));
                        }
                        break;

                    case DECIMAL:
                        if (cell.getCellType() == CellType.NUMERIC) {
                            pstmt.setDouble(i + 1, cell.getNumericCellValue());
                        } else {
                            pstmt.setDouble(i + 1, Double.parseDouble(cell.getStringCellValue().trim()));
                        }
                        break;

                    case BOOLEAN:
                        if (cell.getCellType() == CellType.BOOLEAN) {
                            pstmt.setBoolean(i + 1, cell.getBooleanCellValue());
                        } else {
                            String val = cell.getStringCellValue().trim().toLowerCase();
                            pstmt.setBoolean(i + 1, val.equals("true") || val.equals("1") || val.equals("sí") || val.equals("si"));
                        }
                        break;

                    case DATE:
                        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                            pstmt.setDate(i + 1, new java.sql.Date(cell.getDateCellValue().getTime()));
                        } else {
                            pstmt.setString(i + 1, cell.getStringCellValue());
                        }
                        break;

                    case STRING:
                    default:
                        cell.setCellType(CellType.STRING);
                        pstmt.setString(i + 1, cell.getStringCellValue().trim());
                }

            } catch (Exception e) {
                System.err.println("Error procesando celda (" + field.getName() + "): " + e.getMessage());
                pstmt.setObject(i + 1, null); // evita parar el insert
            }
        }
    }

}
