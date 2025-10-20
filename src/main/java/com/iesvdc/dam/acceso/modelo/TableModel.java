package com.iesvdc.dam.acceso.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * El modelo que almacena información de una tabla y su lista de campos.
 */
public class TableModel {
    private final String name;
    private final List<FieldModel> fields = new ArrayList<>();

    public TableModel(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<FieldModel> getFields() {
        return fields;
    }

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