package com.iesvdc.dam.acceso.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
// import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase encargada de gestionar la conexión con una base de datos MySQL.
 * <p>
 * Utiliza un archivo de propiedades (por defecto {@code config.properties})
 * para obtener los parámetros de conexión (host, puerto, usuario, contraseña, etc.).
 * </p>
 *
 * @see java.sql.Connection
 * @see java.sql.DriverManager
 * @see com.iesvdc.dam.acceso.conexion.Config
 */
public class Conexion {
    
    /**
      * Establece una conexión con la base de datos MySQL utilizando los parámetros definidos
      * en un fichero de propiedades llamado <b>config.properties</b>.
      * <p>
      * El fichero debe contener las claves:
      * <ul>
      *     <li><b>host</b>: dirección del servidor de base de datos</li>
      *     <li><b>port</b>: puerto del servidor (por ejemplo, 3306)</li>
      *     <li><b>database</b>: nombre de la base de datos</li>
      *     <li><b>user</b>: usuario de conexión</li>
      *     <li><b>password</b>: contraseña del usuario</li>
      * </ul>
      * <p>
      * Si ocurre algún error al leer el fichero o establecer la conexión, se muestra un mensaje
      * descriptivo por consola y se devuelve {@code null}.
      *
      * @return un objeto {@link java.sql.Connection} si la conexión se establece correctamente;
      *         {@code null} si ocurre algún error durante el proceso.
      *
      *
      * @see java.util.Properties
      * @see java.sql.Connection
      * @see java.sql.DriverManager
      */
    public static Connection getConnection(String dbName) {
        Properties props = Config.getProperties("config.properties");
        Connection conn=null;

        String user = props.getProperty("user");
        String password = props.getProperty("password");
        String cadenaConexion = 
            "jdbc:mysql://" + 
            props.getProperty("host")+ //host
            ":"+
            props.getProperty("port") // puerto
            +"/";

        try {            
            conn = DriverManager.getConnection(cadenaConexion, user, password);

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
                System.out.println("Base de datos '" + dbName + "' verificada o creada correctamente.");
            }

            conn.close();
            String URL = cadenaConexion + dbName;
            conn = DriverManager.getConnection(URL, user, password);
            System.out.println("Conectado a la base de datos '" + dbName + "' correctamente.");            
        } catch (SQLException sqle) {
            System.err.println(
                "Error al conectar a la base de datos: "+
                sqle.getLocalizedMessage());            
        } 
        
        return conn;

    }

}
