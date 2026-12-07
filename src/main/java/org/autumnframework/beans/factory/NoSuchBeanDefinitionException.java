package org.autumnframework.beans.factory;

import org.autumnframework.beans.BeansException;

public class NoSuchBeanDefinitionException extends BeansException {

    public NoSuchBeanDefinitionException(String message, String beanName) {
        super(message + beanName);
    }
}
