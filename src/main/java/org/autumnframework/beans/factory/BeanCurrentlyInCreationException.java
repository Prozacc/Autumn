package org.autumnframework.beans.factory;

import org.autumnframework.beans.BeansException;

public class BeanCurrentlyInCreationException extends BeansException {

    public BeanCurrentlyInCreationException(String message, String beanName) {
        super(message + beanName);
    }

    public BeanCurrentlyInCreationException(String message) {
        super(message);
    }
}
