package com.iesvdc.dam.acceso;

import java.sql.Connection;
import java.util.Scanner;

import com.iesvdc.dam.acceso.conexion.Conexion;
import com.iesvdc.dam.acceso.excelutil.ExcelReader;
import com.iesvdc.dam.acceso.excelutil.ExcelWriter;
import com.iesvdc.dam.acceso.modelo.WorkbookModel;
import com.iesvdc.dam.acceso.dbutil.DatabaseCreator;
import com.iesvdc.dam.acceso.dbutil.DatabaseInserter;

public class Excel2Database {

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

        try ( Scanner sc = new Scanner(System.in)) {

                System.out.println("\n¿Qué deseas hacer?");
                System.out.println("1. Importar Excel → Base de Datos");
                System.out.println("2. Exportar Base de Datos → Excel");
                System.out.print("Selecciona una opción 1 o 2: ");
                String opcion = sc.nextLine().trim();

                // Establecer conexión a la base de datos
                try (Connection conexion = Conexion.getConnection(dbName)) {

                    if (conexion == null) {
                        System.err.println("No se pudo establecer conexión con la base de datos.");
                        System.exit(1);
                    }
                    
                    // Ejecutar la opción seleccionada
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

    // Realiza la importación del Excel a la base de datos
    private static void importarExcel(String excelFile, Connection conexion) throws Exception {
        System.out.println("Leyendo el fichero Excel: " + excelFile + " ...");
        WorkbookModel workbook = ExcelReader.readExcel(excelFile);
        System.out.println(workbook);

        System.out.println("Creando tablas en la base de datos...");
        DatabaseCreator.createDatabaseFromWorkbook(conexion, workbook);

        System.out.println("Insertando datos...");
        DatabaseInserter.insertDataFromExcel(conexion, workbook, excelFile);

        System.out.println("Importación completada correctamente.");
    }

    // Realiza la exportación de la base de datos al Excel
    private static void exportarExcel(Connection conexion, String dbName) throws Exception {
        String outputPath = "datos/salida.xlsx";
        ExcelWriter.exportToExcel(conexion, outputPath, dbName);
    }
}
