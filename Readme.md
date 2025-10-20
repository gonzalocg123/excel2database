# Proyecto **excel2database**

Programa ejemplo en Java que vuelca un archivo Excel a una base de datos MySQL.

Este programa genérico en java (proyecto Maven) es un ejercicio simple que vuelca un libro Excel (xlsx) a una base de datos (MySQL) y viceversa. El programa lee la configuración de la base de datos de un fichero "properties" de Java y luego, con apache POI, leo las hojas, el nombre de cada hoja será el nombre de las tablas, la primera fila de cada hoja será el nombre de los atributos de cada tabla (hoja) y para saber el tipo de dato, tendré que preguntar a la segunda fila qué tipo de dato tiene.

Procesamos el fichero Excel y creamos una estructura de datos con la información siguiente: La estructura principal es el libro, que contiene una lista de tablas y cada tabla contiene tuplas nombre del campo y tipo de dato.


## 📊 Ejecución del programa

Se ejecuta desde línea de comandos:

```bash
java -jar target/excel2database-1.0-SNAPSHOT-jar-with-dependencies.jar -f datos/personas.xlsx -db agenda
```

Pasos que realiza:

1. Conecta con MySQL usando `config.properties`.  
2. Lee el archivo Excel y genera un modelo de tablas en memoria.  
3. Crea las tablas si no existen.  
4. Inserta los datos del Excel en las tablas.  
5. Exporta la base de datos completa a `datos/salida.xlsx`.  


---

## Requisitos

- Java 21 o superior  
- Maven 3.8+  
- MySQL 8+ (o MariaDB compatible)  
- Docker (opcional, para levantar MySQL y Adminer rápidamente)  

Las dependencias necesarias se gestionan desde Maven (`pom.xml`): Apache POI, MySQL Connector/J, Log4j.

---

## Instalación y compilación

1. Clonar el proyecto o descargar el código.  
2. Ejecutar Maven para compilar y generar el JAR con dependencias:

```bash
mvn clean package
```

Se generará:

```
target/excel2database-1.0-SNAPSHOT-jar-with-dependencies.jar
```

---



## Cómo crear este proyecto maven desde cero

Instalamos las dependencias Maven:

* apache poi
* apache poi ooxml
* mysql 

## El archivo de propiedades (`config.properties`)

Creamos el archivo **`config.properties`**:

```bash
user=root
password=s83n38DGB8d72
useUnicode=yes
useJDBCCompliantTimezoneShift=true
port=33307
database=agenda
host=localhost
driver=MySQL
outputFile=datos/salida.xlsx
inputFile=datos/entrada.xlsx
useSSL=false
serverTimezone=Europe/Madrid
allowPublicKeyRetrieval=true
```

En producción **jamás** debemos de usar estos parámetros:

* `useSSL=false`: No encripta la conexión.
* `allowPublicKeyRetrieval=true`: No comprueba el certificado (como el candado rojo del navegador)

## Detectando qué tipo de dato hay con Apache POI

En este proyecto se utiliza **Apache POI** para analizar las celdas de un archivo Excel (.xlsx) y determinar su tipo de dato, que se traducirá automáticamente a tipos SQL para crear la base de datos.

Cada celda se inspecciona con `cell.getCellType()` y se traduce a un tipo de dato de nuestro modelo `FieldType` (`INTEGER`, `DECIMAL`, `STRING`, `DATE`, `BOOLEAN`). Las fechas se detectan con `DateUtil.isCellDateFormatted(cell)`.

El código de referencia del proyecto sería similar a este:

```java
private static FieldType inferType(Cell cell) {
    switch (cell.getCellType()) {
        case NUMERIC:
            if (DateUtil.isCellDateFormatted(cell)) return FieldType.DATE;
            double val = cell.getNumericCellValue();
            return (val == Math.floor(val)) ? FieldType.INTEGER : FieldType.DECIMAL;
        case BOOLEAN:
            return FieldType.BOOLEAN;
        case STRING:
            String s = cell.getStringCellValue().trim().toLowerCase();
            if (s.equals("true") || s.equals("false")) return FieldType.BOOLEAN;
            try {
                Double.parseDouble(s);
                return s.contains(".") ? FieldType.DECIMAL : FieldType.INTEGER;
            } catch (NumberFormatException e) {
                return FieldType.STRING;
            }
        default:
            return FieldType.STRING;
    }
}
```

Este método es utilizado por `ExcelReader.readExcel(String filePath)` para generar el modelo `WorkbookModel` que luego se usa para crear tablas y volcar datos en la base de datos.

## Apéndice: Repaso de SQL

Para crear la base de datos utilizada en este proyecto:

```sql
CREATE DATABASE `agenda` COLLATE 'utf16_spanish_ci';
```

Crear la tabla de ejemplo `personas`:

```sql
CREATE TABLE `personas` (
  `nombre` VARCHAR(100) NOT NULL,
  `apellidos` VARCHAR(300) NOT NULL,
  `email` VARCHAR(100),
  `telefono` VARCHAR(12),
  `genero` ENUM('FEMENINO','MASCULINO','NEUTRO','OTRO') NOT NULL,
  `id` INT NOT NULL AUTO_INCREMENT PRIMARY KEY
) ENGINE=InnoDB;
```

Insertar un registro de ejemplo:

```sql
INSERT INTO `personas` (`nombre`, `apellidos`, `email`, `telefono`, `genero`)
VALUES ('Juan', 'Sin Miedo', 'juan@sinmiedo.com', '+34555123456', 'OTRO');
```

Consultas de ejemplo:

```sql
SELECT * FROM `personas` LIMIT 50;
SELECT * FROM `personas` LIMIT 5 OFFSET 10;
```
