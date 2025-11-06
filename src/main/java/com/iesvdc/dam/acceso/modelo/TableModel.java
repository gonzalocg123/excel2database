package com.iesvdc.dam.acceso.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * El modelo que almacena información de una tabla y su lista de campos.
 * 
 * @see FieldModel
 */
public class TableModel {
    private final String name;
    private final List<FieldModel> fields = new ArrayList<>();

    /**
     * Constructor de una tabla.
     *
     * @param name nombre de la tabla
     */
    public TableModel(String name) {
        this.name = name;
    }

    /**
     * Obtiene el nombre de la tabla.
     *
     * @return nombre de la tabla
     */
    public String getName() {
        return name;
    }

    /**
     * Obtiene la lista de campos de la tabla.
     *
     * @return lista de {@link FieldModel}
     */
    public List<FieldModel> getFields() {
        return fields;
    }

    /**
     * Añade un campo a la tabla.
     *
     * @param field campo a añadir
     */
    public void addField(FieldModel field) {
        fields.add(field);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Tabla: " + name + "\n");
        for (FieldModel f : fields) {
            sb.append("   - ").append(f.toString()).append("\n");
        }
        return sb.toString();
    }
}