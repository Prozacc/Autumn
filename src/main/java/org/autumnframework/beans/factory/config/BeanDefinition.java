package org.autumnframework.beans.factory.config;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean 的各种属性
 */
public class BeanDefinition {

    private Class<?> beanClass;   // bean的 class

    private String scope = "singleton"; // singleton 或者 prototype

    private List<PropertyValue> propertyValues = new ArrayList<>();


    public BeanDefinition() {}

    public BeanDefinition(Class<?> aClass) {
    }


    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public Class<?> getBeanClass() {
        return this.beanClass;
    }

    public String getScope() {
        return this.scope;
    }

    public void addPropertyValue(PropertyValue pv) {
        propertyValues.add(pv);
    }

    public List<PropertyValue> getPropertyValues() {
        return propertyValues;
    }

}
