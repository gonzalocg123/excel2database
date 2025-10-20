package com.iesvdc.dam.acceso.modelo;

import java.util.List;


/**
 * El modelo que almacena el libro o lista de tablas.
 */
public class WorkbookModel {
    private final List<TableModel> tables;

    public WorkbookModel(List<TableModel> tables) {
        this.tables = tables;
    }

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