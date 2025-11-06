package com.iesvdc.dam.acceso.modelo;

/**
 * Representa un campo o columna de una tabla.
 * Contiene nombre y tipo de dato del campo.
 *
 * @see FieldType
 */
public class FieldModel {
    private final String name;
    private final FieldType type;

    /**
     * Constructor de un campo de tabla.
     *
     * @param name nombre del campo
     * @param type tipo de dato del campo
     */
    public FieldModel(String name, FieldType type) {
        this.name = name;
        this.type = type;
    }

    /**
     * Obtiene el nombre del campo.
     *
     * @return nombre del campo
     */
    public String getName() {
        return name;
    }

    /**
     * Obtiene el tipo de dato del campo.
     *
     * @return tipo de dato
     */
    public FieldType getType() {
        return type;
    }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }
}
