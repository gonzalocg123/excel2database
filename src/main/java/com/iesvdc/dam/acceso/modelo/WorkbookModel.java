package com.iesvdc.dam.acceso.modelo;

import java.util.List;


/**
 * Representa un libro Excel en memoria, conteniendo múltiples tablas.
 *
 * @see TableModel
 */
public class WorkbookModel {
    private final List<TableModel> tables;

    /**
     * Constructor de un libro de tablas.
     *
     * @param tables lista de {@link TableModel} que contiene el libro
     */
    public WorkbookModel(List<TableModel> tables) {
        this.tables = tables;
    }

    /**
     * Obtiene la lista de tablas del libro.
     *
     * @return lista de {@link TableModel}
     */
    public List<TableModel> getTables() {
        return tables;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("--- Estructura del libro ---\n");
        for (TableModel t : tables) {
            sb.append(t.toString()).append("\n");
        }
        return sb.toString();
    }
}