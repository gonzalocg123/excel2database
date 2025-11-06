package com.iesvdc.dam.acceso;

import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

import org.apache.poi.ss.usermodel.*;

import com.iesvdc.dam.acceso.conexion.Conexion;
import com.iesvdc.dam.acceso.excelutil.ExcelReader;
import com.iesvdc.dam.acceso.excelutil.ExcelWriter;
import com.iesvdc.dam.acceso.modelo.*;


/**
 * Aplicación principal para importar datos desde un archivo Excel a MySQL
 * o exportar datos de MySQL a Excel.
 * 
 * @author Gonzalo Chica Godino
 * @version 1.0
 * <p>
 * La aplicación se ejecuta desde línea de comandos con los argumentos:
 * </p>
 * <ul>
 *     <li>{@code -f <archivo.xlsx>} : Archivo Excel de entrada</li>
 *     <li>{@code -db <nombreBD>}   : Nombre de la base de datos MySQL</li>
 * </ul>
 *
 * <p>Ofrece opciones al usuario mediante consola para importar o exportar datos.</p>
 *
 * @see Conexion
 * @see ExcelReader
 * @see ExcelWriter
 * @see WorkbookModel
 */
public class Excel2Database {

    /**
     * Método principal que inicia la aplicación.
     *
     * @param args argumentos de línea de comandos:
     *             {@code -f <archivo.xlsx>} para especificar archivo Excel,
     *             {@code -db <nombreBD>} para especificar la base de datos
     */
    public static void main(String[] args) {
        System.out.println("INICIANDO Excel2Database");

        if (args.length != 4) {
            System.err.println("Uso correcto:");
            System.err.println("  excel2database -f <fichero.xlsx> -db <nombreBD>");
            System.exit(1);
        }

        String excelFile = null;
        String dbName = null;

        // Parseo de argumentos
        for (int i = 0; i < args.length; i++) {
            if ("-f".equals(args[i]) && i + 1 < args.length) {
                excelFile = args[++i];
            } else if ("-db".equals(args[i]) && i + 1 < args.length) {
                dbName = args[++i];
            }
        }

        if (excelFile == null || dbName == null) {
            System.err.println("Error: debes indicar el fichero Excel y el nombre de la base de datos.");
            System.exit(1);
        }

        try (Scanner sc = new Scanner(System.in)) {

            System.out.println("\n¿Qué deseas hacer?");
            System.out.println("1. Importar Excel → Base de Datos");
            System.out.println("2. Exportar Base de Datos → Excel");
            System.out.print("Selecciona una opción 1 o 2: ");
            String opcion = sc.nextLine().trim();

            try (Connection conexion = Conexion.getConnection(dbName)) {

                if (conexion == null) {
                    System.err.println("No se pudo establecer conexión con la base de datos.");
                    System.exit(1);
                }

                switch (opcion) {
                    case "1" -> {
                        System.out.println("\n--- Importando Excel → Base de Datos ---");
                        importarExcel(excelFile, conexion);
                    }
                    case "2" -> {
                        System.out.println("\n-- Exportando Base de Datos → Excel ---");
                        exportarExcel(conexion, dbName);
                    }
                    default -> System.err.println("Opción no válida. Debes elegir 1 o 2.");
                }

            } catch (Exception e) {
                System.err.println("Error general: " + e.getMessage());
            }

            System.out.println("\n--- FIN DEL PROGRAMA ---");
        }
    }

    /**
     * Importa un archivo Excel a la base de datos.
     *
     * @param excelFile ruta del archivo Excel de entrada
     * @param conexion  conexión activa a la base de datos
     */
    private static void importarExcel(String excelFile, Connection conexion) throws Exception {
        System.out.println("Leyendo el fichero Excel: " + excelFile + " ...");
        WorkbookModel workbook = ExcelReader.readExcel(excelFile);
        System.out.println(workbook);

        System.out.println("Creando tablas en la base de datos...");
        createTablesFromWorkbook(conexion, workbook);

        System.out.println("Insertando datos...");
        insertDataFromExcel(conexion, workbook, excelFile);

        System.out.println("Importación completada correctamente.");
    }


    /**
     * Exporta los datos de la base de datos a un archivo Excel.
     *
     * @param conexion conexión activa a la base de datos
     * @param dbName   nombre de la base de datos a exportar
     */
    private static void exportarExcel(Connection conexion, String dbName) throws Exception {
        String outputPath = "datos/salida.xlsx";
        ExcelWriter.exportToExcel(conexion, outputPath, dbName);
    }

    /**
     * Crea tablas en la base de datos a partir del modelo leído del Excel.
     *
     * @param conexion conexión activa a la base de datos
     * @param workbook modelo de libro Excel con las tablas y campos
     */
    private static void createTablesFromWorkbook(Connection conexion, WorkbookModel workbook) {
        if (conexion == null) {
            System.err.println("Error: conexión nula.");
            return;
        }

        for (var table : workbook.getTables()) {
            String sql = generateCreateTableSQL(table);

            try (Statement stmt = conexion.createStatement()) {
                System.out.println("Creando tabla: " + table.getName());
                System.out.println("SQL: " + sql + "\n");
                stmt.execute(sql);
                System.out.println("Tabla creada correctamente.\n");
            } catch (SQLException e) {
                System.err.println("Error creando la tabla '" + table.getName() + "': " + e.getMessage() + "\n");
            }
        }
    }

    /**
     * Genera la sentencia SQL {@code CREATE TABLE} para una tabla.
     *
     * @param table modelo de tabla
     * @return sentencia SQL para crear la tabla
     */
    private static String generateCreateTableSQL(TableModel table) {
        String columns = table.getFields().stream()
                .map(f -> f.getName() + " " + mapFieldType(f.getType()))
                .reduce((a, b) -> a + ",\n   " + b)
                .orElse("");
        return "CREATE TABLE IF NOT EXISTS " + table.getName() + " (\n   " + columns + "\n);";
    }

    /**
     * Mapea el tipo de dato de {@link FieldType} a un tipo SQL compatible.
     *
     * @param type tipo de campo
     * @return tipo SQL como cadena
     */
    private static String mapFieldType(FieldType type) {
        return switch (type) {
            case INTEGER -> "INT";
            case DECIMAL -> "DECIMAL(10,2)";
            case STRING -> "VARCHAR(100)";
            case DATE -> "DATE";
            case BOOLEAN -> "BOOLEAN";
            default -> "VARCHAR(100)";
        };
    }

    /**
     * Inserta los datos del archivo Excel en la base de datos.
     *
     * @param conexion      conexión activa
     * @param workbookModel modelo del libro Excel
     * @param excelPath     ruta del archivo Excel
     */
    private static void insertDataFromExcel(Connection conexion, WorkbookModel workbookModel, String excelPath) {
        if (conexion == null || workbookModel == null) {
            System.err.println("Error de conexión o modelo workbook nulo.");
            return;
        }

        try (FileInputStream fis = new FileInputStream(new File(excelPath));
            Workbook excelWorkbook = WorkbookFactory.create(fis)) {

            for (int i = 0; i < excelWorkbook.getNumberOfSheets(); i++) {
                Sheet sheet = excelWorkbook.getSheetAt(i);
                TableModel tableModel = workbookModel.getTables().get(i);

                if (tableModel == null || sheet == null) continue;

                System.out.println("Insertando datos en la tabla: " + tableModel.getName());

                String insertSQL = buildInsertSQL(tableModel);
                try (PreparedStatement pstmt = conexion.prepareStatement(insertSQL)) {

                    Iterator<Row> rowIterator = sheet.iterator();
                    if (rowIterator.hasNext()) rowIterator.next(); // saltar cabecera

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

    /**
     * Construye una sentencia SQL {@code INSERT INTO} para la tabla.
     *
     * @param table tabla a insertar datos
     * @return sentencia SQL con parámetros {@code ?} para PreparedStatement
     */
    private static String buildInsertSQL(TableModel table) {
        StringBuilder sb = new StringBuilder("INSERT INTO ");
        sb.append(table.getName()).append(" (");

        var fields = table.getFields();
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

    /**
     * Obtiene el valor de una celda Excel convertido al tipo correspondiente de la tabla.
     *
     * @param cell celda del Excel
     * @param type tipo de campo esperado
     * @return valor convertido; {@code null} si no se puede convertir
     */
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


    /**
     * Rellena un PreparedStatement con los valores de una fila Excel.
     *
     * @param pstmt  PreparedStatement a rellenar
     * @param row    fila del Excel
     * @param fields lista de campos de la tabla
     */
    private static void fillPreparedStatement(PreparedStatement pstmt, Row row, List<FieldModel> fields) throws SQLException {
        for (int i = 0; i < fields.size(); i++) {
            Cell cell = row.getCell(i);
            Object value = (cell != null) ? getCellValue(cell, fields.get(i).getType()) : null;
            pstmt.setObject(i + 1, value);
        }
    }
}
