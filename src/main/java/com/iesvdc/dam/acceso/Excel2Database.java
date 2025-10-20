package com.iesvdc.dam.acceso;

import java.sql.Connection;
import java.util.Properties;

import com.iesvdc.dam.acceso.conexion.Conexion;
import com.iesvdc.dam.acceso.conexion.Config;
import com.iesvdc.dam.acceso.excelutil.ExcelReader;
import com.iesvdc.dam.acceso.excelutil.ExcelWriter;
import com.iesvdc.dam.acceso.modelo.WorkbookModel;
import com.iesvdc.dam.acceso.dbutil.DatabaseCreator;
import com.iesvdc.dam.acceso.dbutil.DatabaseInserter;

import java.sql.DriverManager;

/**
 * Este programa genérico en java (proyecto Maven) es un ejercicio 
 * simple que vuelca un libro Excel (xlsx) a una base de datos (MySQL) 
 * y viceversa. El programa lee la configuración de la base de datos 
 * de un fichero "properties" de Java y luego, con apache POI, leo 
 * las hojas, el nombre de cada hoja será el nombre de las tablas, 
 * la primera fila de cada hoja será el nombre de los atributos de 
 * cada tabla (hoja) y para saber el tipo de dato, tendré que 
 * preguntar a la segunda fila qué tipo de dato tiene. 
 * 
 * Procesamos el fichero Excel y creamos una estructura de datos 
 * con la información siguiente: La estructura principal es el libro, 
 * que contiene una lista de tablas y cada tabla contiene tuplas 
 * nombre del campo y tipo de dato.
 *
 */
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

        try {
            // Configuración base
            Properties props = Config.getProperties("config.properties");
            String host = props.getProperty("host", "localhost");
            String port = props.getProperty("port", "3306");
            String user = props.getProperty("user", "root");
            String password = props.getProperty("password", "");

            // Conexión a MySQL (nombre BD dinámico)
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?serverTimezone=UTC";
            try (Connection conexion = DriverManager.getConnection(url, user, password)) {
                System.out.println("Conectado correctamente a la base de datos: " + dbName);

                // Leer Excel y generar modelo
                System.out.println("\nLeyendo el fichero Excel: " + excelFile + " ...");
                WorkbookModel workbook = ExcelReader.readExcel(excelFile);
                System.out.println(workbook.toString());

                // Crear tablas en BD
                System.out.println("Creando tablas en la base de datos...");
                DatabaseCreator.createDatabaseFromWorkbook(conexion, workbook);

                // Insertar datos
                System.out.println("Insertando datos en la base de datos...");
                DatabaseInserter.insertDataFromExcel(conexion, workbook, excelFile);

                // Exportar BD a Excel
                System.out.println("Exportando base de datos a Excel...");
                String outputPath = "datos/salida.xlsx";
                ExcelWriter.exportToExcel(conexion, outputPath);

                System.out.println("\n--- FIN DEL PROGRAMA ---");
            }

        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }
}