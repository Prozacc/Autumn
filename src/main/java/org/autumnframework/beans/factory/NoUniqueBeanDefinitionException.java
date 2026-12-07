package org.autumnframework.beans.factory;

import org.autumnframework.beans.BeansException;

public class NoUniqueBeanDefinitionException extends BeansException {

    private final String beanName;

    public NoUniqueBeanDefinitionException(String message, String beanName) {
        super(message);
        this.beanName = beanName;
    }
}
