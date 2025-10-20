package com.iesvdc.dam.acceso.dbutil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import com.iesvdc.dam.acceso.modelo.*;

/**
 * Crea tablas en la base de datos a partir del modelo de un libro Excel.
 */
public class DatabaseCreator {

    /**
     * Crea las tablas definidas en el WorkbookModel.
     *
     * @param conexion Conexión abierta a la base de datos MySQL
     * @param workbook Modelo del libro Excel
     */
    public static void createDatabaseFromWorkbook(Connection conexion, WorkbookModel workbook) {
        if (conexion == null) {
            System.err.println("Error: conexión nula.");
            return;
        }

        for (TableModel table : workbook.getTables()) {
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
     * Genera la sentencia SQL CREATE TABLE para una tabla.
     */
    private static String generateCreateTableSQL(TableModel table) {
        String columns = table.getFields().stream()
                .map(f -> f.getName() + " " + mapFieldType(f.getType()))
                .reduce((a, b) -> a + ",\n   " + b)
                .orElse("");
        return "CREATE TABLE IF NOT EXISTS " + table.getName() + " (\n   " + columns + "\n);";
    }


    /**
     * Traduce los tipos del modelo a tipos SQL.
     */
    private static String mapFieldType(FieldType type) {
        switch (type) {
            case INTEGER:
                return "INT";
            case DECIMAL:
                return "DECIMAL(10,2)";
            case STRING:
                return "VARCHAR(100)";
            case DATE:
                return "DATE";
            case BOOLEAN:
                return "BOOLEAN";
            default:
                return "VARCHAR(100)";
        }
    }
}
