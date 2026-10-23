package org.autumnframework.beans.factory.config;

public class PropertyValue {

    private String name;

    private Object value;

    private Boolean ref;

    public PropertyValue(String name, Object value, boolean ref) {
        this.name = name;
        this.value = value;
        this.ref = ref;
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }

    public Boolean getRef() {
        return ref;
    }
}
