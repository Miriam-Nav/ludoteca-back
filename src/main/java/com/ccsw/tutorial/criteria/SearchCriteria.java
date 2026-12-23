package com.ccsw.tutorial.common.criteria;

// Condición de filtro para usarla en Specifications
public class SearchCriteria {

    // Campo por el que se quiere filtrar
    private String key;
    // Operación para aplicar
    private String operation;
    // Valor que se quiere buscar
    private Object value;

    public SearchCriteria(String key, String operation, Object value) {

        this.key = key;
        this.operation = operation;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

}
