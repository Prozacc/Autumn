package org.autumnframework.beans.factory;


import org.autumnframework.beans.BeansException;

public class BeanCreationException extends BeansException {

    public BeanCreationException(String message, String beanName) {
        super(message);
    }

    public BeanCreationException(String msg, Throwable e) {
        super(msg, e);
    }
}
